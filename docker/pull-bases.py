"""Download verified linux/amd64 layers of official Docker Library images."""
import concurrent.futures, hashlib, json, os, pathlib, shutil, tempfile, time
import urllib.request as http
cache=pathlib.Path(tempfile.gettempdir())/'menu-image-cache'
cache.mkdir(exist_ok=True)
accept=', '.join(['application/vnd.oci.image.index.v1+json','application/vnd.docker.distribution.manifest.list.v2+json','application/vnd.oci.image.manifest.v1+json','application/vnd.docker.distribution.manifest.v2+json'])

def download(spec):
    name,tag=spec.split(':')
    repo='library/'+name
    token=json.load(http.urlopen('https://auth.docker.io/token?service=registry.docker.io&scope=repository:'+repo+':pull', timeout=30))['token']
    def get(path):
        return http.urlopen(http.Request('https://registry-1.docker.io/v2/'+repo+'/'+path,headers={'Authorization':'Bearer '+token,'Accept':accept}),timeout=120)
    def manifest(ref):
        raw=get('manifests/'+ref).read()
        if ref.startswith('sha256:') and hashlib.sha256(raw).hexdigest()!=ref[7:]: raise ValueError('manifest digest')
        return json.loads(raw)
    idx=manifest(tag)
    desc=next(d for d in idx['manifests'] if d['platform'].get('os')=='linux' and d['platform'].get('architecture')=='amd64')
    m=manifest(desc['digest'])
    for d in [m['config']]+m['layers']:
        digest=d['digest'][7:];target=cache/digest
        if target.exists() and target.stat().st_size==d['size']:continue
        tmp=cache/(digest+'.'+name+'.tmp')
        for attempt in range(3):
            try:
                with get('blobs/'+d['digest']) as src,tmp.open('wb') as dst:shutil.copyfileobj(src,dst)
                with tmp.open('rb') as f: actual=hashlib.file_digest(f,'sha256').hexdigest()
                if actual!=digest: raise ValueError('layer digest')
                tmp.replace(target);break
            except Exception:
                if attempt==2:raise
                time.sleep(2)
    (cache/(name+'.json')).write_text(json.dumps({'source':spec,'digest':desc['digest'],'manifest':m}))
    print(spec,'verified',flush=True)
if __name__=='__main__':
    with concurrent.futures.ThreadPoolExecutor(3) as pool:
        for job in [pool.submit(download,s) for s in ('eclipse-temurin:17-jre-alpine','nginx:stable-alpine','postgres:15-alpine')]:job.result()
