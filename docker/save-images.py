"""Create a docker-load archive for linux/amd64 using the verified Docker Library layers."""
import gzip,hashlib,io,json,os,pathlib,shutil,tarfile,tempfile,zipfile
cache=pathlib.Path(tempfile.gettempdir())/'menu-image-cache'
v=pathlib.Path(__file__).resolve().parents[1]
out=v.parent/'Отчёты'/'Итог'
out.mkdir(exist_ok=True,parents=True)
def compact(value):
    return json.dumps(value,ensure_ascii=False,separators=(',',':')).encode()
def sha(data):
    return hashlib.sha256(data).hexdigest()
def filehash(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()
def tar_entry(archive,name,data,mode=0o644):
    info=tarfile.TarInfo(name);info.mode=mode;info.size=len(data)
    archive.addfile(info,io.BytesIO(data))
def app_layer(files):
    buffer=io.BytesIO()
    with tarfile.open(fileobj=buffer,mode='w') as layer:
        for name,src,mode in files:tar_entry(layer,name,src.read_bytes(),mode)
    return buffer.getvalue()
def getbase(name):
    base=json.loads((cache/(name+'.json')).read_bytes());m=base['manifest']
    config=json.loads((cache/m['config']['digest'][7:]).read_bytes())
    assert config['os']=='linux' and config['architecture']=='amd64'
    return base,config
def pack(target):
    manifests=[];saved=set();locks={}
    with tarfile.open(target,'w') as tar:
        for module in ['users','catalog','promotions','publication','web','db']:
            base_name={'web':'nginx','db':'postgres'}.get(module,'eclipse-temurin')
            base,cfg=getbase(base_name);locks[base_name]=(base['source']+'@'+base['digest'])
            layers=[]
            for desc,diff in zip(base['manifest']['layers'],cfg['rootfs']['diff_ids'],strict=True):
                key=diff.split(':')[1];name='layers/'+key+'/layer.tar';layers.append(name)
                if name in saved:continue
                blob=cache/desc['digest'][7:]
                if filehash(blob)!=desc['digest'][7:]:raise ValueError('bad compressed layer')
                with tempfile.TemporaryDirectory() as tmp:
                    layer=pathlib.Path(tmp)/'layer.tar'
                    with gzip.open(blob,'rb') as src,layer.open('wb') as dst:shutil.copyfileobj(src,dst,1024*1024)
                    if filehash(layer)!=key:raise ValueError('bad diff id')
                    tar.add(layer,arcname=name,recursive=False)
                saved.add(name)
            if module=='web':
                files=[('usr/share/nginx/html/'+p.name,p,0o644) for p in (v/'frontend/dist').iterdir() if p.is_file()]
                config=v/'nginx/config'
                files.extend(('etc/nginx/'+p.relative_to(config).as_posix(),p,0o644) for p in sorted(config.rglob('*')) if p.is_file())
            elif module=='db':
                files=[('docker-entrypoint-initdb.d/10-menu.sh',v/'docker/init-databases.sh',0o755)]
            else:
                files=[('opt/menu/app.jar',v/module/'target'/(module+'-2.0.0.jar'),0o644)]
                cfg['config'].update(User='10001:10001',Entrypoint=['java','-XX:MaxRAMPercentage=65','-jar','/opt/menu/app.jar'],Cmd=None)
            raw=app_layer(files);key=sha(raw);name='layers/'+key+'/layer.tar';tar_entry(tar,name,raw);layers.append(name)
            cfg['rootfs']['diff_ids'].append('sha256:'+key)
            cfg.setdefault('history',[]).append({'created_by':'COPY cafe-menu '+module})
            cfg['config']['Labels']=cfg['config'].get('Labels') or {}
            cfg['config']['Labels'].update({'org.opencontainers.image.version':'2.1.0','org.opencontainers.image.base.digest':base['digest']})
            raw=compact(cfg);config_name=sha(raw)+'.json';tar_entry(tar,config_name,raw)
            manifests.append(dict(Config=config_name,RepoTags=['cafe-menu/'+module+':2.1.0'],Layers=layers))
        tar_entry(tar,'manifest.json',compact(manifests))
    return locks
if __name__=='__main__':
    with tempfile.TemporaryDirectory() as tmp:
        root=pathlib.Path(tmp);tar=root/'menu-images.tar';locks=pack(tar)
        # Read back every config and layer reference using Docker archive semantics.
        with tarfile.open(tar) as archive:
            manifests=json.load(archive.extractfile('manifest.json'))
            checked=set()
            for m in manifests:
                raw=archive.extractfile(m['Config']).read()
                assert sha(raw)+'.json'==m['Config']
                cfg=json.loads(raw);assert len(m['Layers'])==len(cfg['rootfs']['diff_ids'])
                for name,diff in zip(m['Layers'],cfg['rootfs']['diff_ids']):
                    if name not in checked:
                        assert hashlib.file_digest(archive.extractfile(name),'sha256').hexdigest()==diff[7:]
                        checked.add(name)
        dest=out/'Электронное меню - Docker.zip';partial=dest.with_suffix('.partial')
        with zipfile.ZipFile(partial,'w',zipfile.ZIP_DEFLATED,compresslevel=2) as z:
            z.write(tar,'menu-images.tar');z.write(v/'compose.yaml','compose.yaml')
            z.write(v/'docker/init-env.ps1','init-env.ps1');z.write(v/'docker/DEPLOY.md','README.md')
            z.writestr('images.json',json.dumps({'platform':'linux/amd64','archive_sha256':filehash(tar),'bases':locks,'images':[m['RepoTags'][0] for m in manifests]},indent=2))
        with zipfile.ZipFile(partial) as z:assert z.testzip() is None
        os.replace(partial,dest)
        print('Verified',len(manifests),'images and',len(checked),'layers.',dest)
