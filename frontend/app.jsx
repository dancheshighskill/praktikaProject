import React,{useEffect,useState} from 'react';
import {useGuestOrder,Basket,IncomingOrders} from './GuestOrder';
import {createRoot} from 'react-dom/client';

const money=v=>Number(v).toLocaleString('ru-RU',{maximumFractionDigits:2})+' ₽';
const date=v=>new Date(v).toLocaleString('ru-RU',{dateStyle:'short',timeStyle:'short'});
async function api(path,method='GET',data){
  const response=await fetch('/api/'+path,{method,cache:'no-store',headers:data?{'Content-Type':'application/json'}:{},body:data?JSON.stringify(data):undefined});
  if(!response.ok){
    const message={400:'Проверьте введённые значения.',401:'Требуется вход. Проверьте пароль или войдите повторно.',404:'Запись не найдена.',409:'Конфликт данных. Проверьте название, категорию или пересечение сроков акции.'};
    throw Object.assign(new Error(message[response.status]||'Сервис недоступен.'),{status:response.status});
  }
  const text=await response.text();
  return text?JSON.parse(text):null;
}
const seasonal=name=>/^сезонное меню(?:$|\s)/i.test(name.trim());
function categoryLabel(name){
  if(!seasonal(name))return name;
  return name.replace(/^Сезонное меню\s+(?:\d{8}-\d{6}|\d{4}-\d{2}-\d{2}|\d{2}\.\d{2}\.\d{4})(?:\s+\d+)?$/i,'Сезонное меню');
}
const empty={name:'',description:'',categoryId:'',price:'',visible:true};
function App(){
  const [admin,mode]=useState(location.hash==='#manager'),[auth,login]=useState(false),[cats,C]=useState([]),[rows,R]=useState([]),[offers,P]=useState([]),[filter,F]=useState(0),[draft,D]=useState(empty),[note,N]=useState(''),[busy,B]=useState(false),[order,setOrder]=useState([]),[unavailable,setUnavailable]=useState(false);
  const orderDraft=useGuestOrder();
  const [incoming,setIncoming]=useState([]);
  async function load(){
    if(!admin){
      try{
        const menu=await api('menu');C(menu.categories);R(menu.dishes);setUnavailable(false);return menu;
      }catch(e){C([]);R([]);setUnavailable(true);throw new Error('Актуальные цены временно недоступны. Обновите страницу позже.')}
      return;
    }
    const manager=await api('session');login(manager);
    if(!manager){C([]);R([]);P([]);return}
    const [categories,dishes,promos,sequence,tickets]=await Promise.all([api('categories'),api('admin/dishes'),api('admin/promotions'),api('admin/order'),api('admin/orders')]);
    C(categories);R(dishes);P(promos);setOrder(sequence);setIncoming(tickets);
  }
  useEffect(()=>{const change=()=>{mode(location.hash==='#manager');N('');R([]);C([]);login(false);D(empty)};addEventListener('hashchange',change);return()=>removeEventListener('hashchange',change)},[]);
  useEffect(()=>{load().catch(e=>N(e.message))},[admin]);
  useEffect(()=>{
    if(!admin||!auth)return;
    let active=true;
    const timer=setInterval(async()=>{
      if(document.hidden)return;
      try{
        const latest=await api('admin/orders');
        if(active)setIncoming(latest);
      }catch(e){
        if(active&&e.status===401){login(false);setIncoming([])}
      }
    },15000);
    return ()=>{active=false;clearInterval(timer)};
  },[admin,auth]);
  async function action(job,msg){
    B(true);N('');
    try{await job();await load();N(msg)}catch(e){N(e.message);if(admin&&!await api('session').catch(()=>false))login(false)}finally{B(false)}
  }
  const field=(key,value)=>D({...draft,[key]:value});
  return <><header><a href={admin?'#':'#manager'}>{admin?'Гостевое меню':'Кабинет менеджера'} ↗</a></header><main><h1>{admin?'Кабинет менеджера':'Меню ресторана'}</h1>
  {note&&<p className="notice" role="status">{note}</p>}
  {!admin?<><nav>{orderDraft.cart.lines.length>0&&<button onClick={()=>document.getElementById('basket').scrollIntoView()}>Ваш заказ ({orderDraft.cart.lines.reduce((sum,l)=>sum+l.quantity,0)})</button>}{[{id:0,name:'Всё меню'},...cats].map(c=><button key={c.id} aria-pressed={filter===c.id} onClick={()=>F(c.id)}>{categoryLabel(c.name)}</button>)}</nav>
  {cats.filter(c=>!filter||c.id===filter).map(c=>{const dishes=rows.filter(d=>d.category_id===c.id&&d.final_price!=null);return dishes.length>0&&<section key={c.id}><h2>{categoryLabel(c.name)}</h2>{dishes.map(d=><article key={d.id}><div><h3>{d.name}</h3><p>{d.description}</p>{d.percent&&<small>Скидка {d.percent}%{!seasonal(c.name)&&<> до {date(d.ends_at)}</>}</small>}</div><strong>{d.percent&&<del>{money(d.price)}</del>}{money(d.final_price)}</strong><button type="button" disabled={orderDraft.sending} onClick={()=>orderDraft.add(d)}>Добавить в заказ</button></article>)}</section>})}
  {!unavailable&&!rows.some(d=>(!filter||filter===d.category_id)&&d.final_price!=null)&&<p>В этом разделе пока нет доступных блюд.</p>}<Basket order={orderDraft} api={api} refresh={load}/></>:!auth?
  <form onSubmit={e=>{e.preventDefault();const password=e.currentTarget.password.value;const username=e.currentTarget.username.value;action(()=>api('login','POST',{username,password}),'Вход выполнен.')}}><label>Имя пользователя<input name="username" defaultValue="manager" autoComplete="username" required/></label><label>Пароль менеджера<input type="password" name="password" autoComplete="current-password" required/></label><button disabled={busy}>Войти</button></form>:
  <><button onClick={()=>action(()=>api('logout','POST',{}),'Вы вышли из кабинета.')}>Выйти</button><IncomingOrders api={api} orders={incoming} refresh={()=>api('admin/orders').then(setIncoming).catch(e=>N(e.message))}/><div className="columns"><section><h2>Блюда</h2>{rows.map(d=><article key={d.id}><div><h3>{d.name}</h3><p>{money(d.price)} · {d.visible?'В меню':'Скрыто'}</p></div><button aria-label={'Изменить '+d.name} onClick={()=>{D({...d,categoryId:d.category_id});document.getElementById('editor').scrollIntoView()}}>Изменить</button></article>)}</section>
  <aside><form id="editor" onSubmit={e=>{e.preventDefault();action(async()=>{await api('admin/dishes'+(draft.id?'/'+draft.id:''),draft.id?'PUT':'POST',{...draft,categoryId:draft.categoryId||cats[0]?.id,price:Number(draft.price)});D(empty)},'Блюдо сохранено.')}}>
  <h2>{draft.id?'Редактирование блюда':'Новое блюдо'}</h2><label>Название<input required maxLength="100" value={draft.name} onChange={e=>field('name',e.target.value)}/></label><label>Категория<select required value={draft.categoryId||cats[0]?.id||''} onChange={e=>field('categoryId',e.target.value)}>{cats.map(c=><option key={c.id} value={c.id}>{categoryLabel(c.name)}</option>)}</select></label><label>Описание<textarea maxLength="600" value={draft.description} onChange={e=>field('description',e.target.value)}/></label><label>Цена, ₽<input type="number" min=".01" max="99999999.99" step=".01" required value={draft.price} onChange={e=>field('price',e.target.value)}/></label><label><input type="checkbox" checked={draft.visible} onChange={e=>field('visible',e.target.checked)}/> Показывать гостям</label><button disabled={busy}>Сохранить блюдо</button> {draft.id&&<button type="button" onClick={()=>D(empty)}>Отмена</button>}</form>
  <form onSubmit={e=>{e.preventDefault();const f=e.currentTarget;action(async()=>{await api('admin/categories','POST',{name:f.category.value});f.reset()},'Категория добавлена.')}}><h2>Новая категория</h2><label>Название категории<input name="category" maxLength="80" required/></label><button disabled={busy}>Добавить категорию</button></form></aside></div>
  <section><h2>Порядок разделов</h2>{order.map((id,index)=><article key={id}><span>{categoryLabel(cats.find(c=>c.id===id)?.name||'')}</span><div>{[-1,1].map(step=><button key={step} disabled={busy||index+step<0||index+step>=order.length} onClick={()=>{const next=[...order];[next[index],next[index+step]]=[next[index+step],next[index]];action(()=>api('admin/order','PUT',next),'Порядок разделов сохранён.')}}>{step<0?'Выше':'Ниже'}</button>)}</div></article>)}</section>
  <section><h2>Акции</h2><form onSubmit={e=>{e.preventDefault();const f=e.currentTarget;action(async()=>{await api('admin/promotions','POST',{dishId:f.dish.value,percent:Number(f.percent.value),startsAt:new Date(f.start.value).toISOString(),endsAt:new Date(f.end.value).toISOString()});f.reset()},'Акция сохранена.')}}><div className="grid"><label>Блюдо<select name="dish" required>{rows.map(d=><option key={d.id} value={d.id}>{d.name}</option>)}</select></label><label>Скидка, %<input name="percent" type="number" required min="1" max="99"/></label><label>Начало<input name="start" type="datetime-local" required/></label><label>Окончание<input name="end" type="datetime-local" required/></label></div><button disabled={busy}>Назначить скидку</button></form>
  {offers.map(o=><article key={o.id}><div><h3>{rows.find(d=>d.id===o.dish_id)?.name}</h3><p>{date(o.starts_at)} - {date(o.ends_at)}</p></div><strong>−{o.percent}%</strong></article>)}</section></>}</main></>
}
createRoot(document.getElementById('root')).render(<App/>);
