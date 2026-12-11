import React,{useEffect,useState} from 'react';

const storageKey='cafe.order.draft';
const receiptsKey='cafe.order.receipts';
const stages={NEW:'Новый',ACCEPTED:'Принят',COOKING:'Готовится',SERVED:'Подан'};
const advance={
  NEW:['ACCEPTED','Принять заказ'],
  ACCEPTED:['COOKING','Начать готовить'],
  COOKING:['SERVED','Отметить поданным']
};

// Match the database migration for a draft or receipt saved before UUIDs were introduced.
function persistedId(value, namespace) {
  if (typeof value !== 'number' || !Number.isSafeInteger(value)) return value;
  const suffix = value.toString(16).padStart(16,'0');
  return '00000000-0000-'+namespace+'-'+suffix.slice(0,4)+'-'+suffix.slice(4);
}

function readReceipts(){
  try{return (JSON.parse(sessionStorage.getItem(receiptsKey))||[]).map(r=>({...r,id:persistedId(r.id,"0005")}))}catch{return []}
}
function GuestStatus({receipt}){
  const [stage,setStage]=useState(null),[error,setError]=useState('');
  useEffect(()=>{
    let active=true,timer;
    const controller=new AbortController();
    async function poll(){
      let finished=false;
      try{
        const r=await fetch('/api/orders/'+receipt.id+'/status',{cache:'no-store',
          signal:controller.signal,headers:{'X-Order-Key':receipt.key}});
        if(!r.ok)throw new Error('Не удалось получить статус');
        const data=await r.json();
        if(active){setStage(data.status);setError('')}
        finished=data.status==='SERVED';
      }catch{if(active)setError('Не удалось обновить статус. Повторяем запрос.')}
      if(active&&!finished)timer=setTimeout(poll,5000);
    }
    poll();
    return ()=>{active=false;clearTimeout(timer);controller.abort()};
  },[receipt.id,receipt.key]);
  return <article><div><h3>Заказ №{receipt.id}</h3><p>Столик {receipt.table} · {money(receipt.total)}</p>
    <p aria-live="polite">Статус: <strong>{stages[stage]||'Уточняем…'}</strong></p>{error&&<small>{error}</small>}</div></article>;
}
const money=value=>Number(value).toLocaleString('ru-RU',{maximumFractionDigits:2})+' ₽';

function requestId(){
  const bytes=crypto.getRandomValues(new Uint8Array(16));
  bytes[6]=(bytes[6]&15)|64;
  bytes[8]=(bytes[8]&63)|128;
  const hex=Array.from(bytes,b=>b.toString(16).padStart(2,'0')).join('');
  return [hex.slice(0,8),hex.slice(8,12),hex.slice(12,16),hex.slice(16,20),hex.slice(20)].join('-');
}
function initial(){
  try{
    const draft=JSON.parse(sessionStorage.getItem(storageKey));
    if(draft?.id && Array.isArray(draft.lines))return {...draft,lines:draft.lines.map(l=>({...l,dishId:persistedId(l.dishId,"0003")}))};
  }catch{/* Storage can be disabled in private windows. */}
  return {id:requestId(),table:'',lines:[]};
}
export function useGuestOrder(){
  const [cart,setCart]=useState(initial);
  const [sending,send]=useState(false);
  const [message,notify]=useState('');
  function save(draft){
    const next={...draft,id:requestId()};
    try{sessionStorage.setItem(storageKey,JSON.stringify(next))}catch{}
    setCart(next);
  }
  function add(d){
    const found=cart.lines.find(l=>l.dishId===d.id);
    if(found?.quantity>=99)return;
    if(!found&&cart.lines.length>=100){notify('В одном заказе может быть до 100 разных блюд.');return}
    const line={dishId:d.id,name:d.name,unitPrice:d.final_price,quantity:(found?.quantity||0)+1};
    save({...cart,lines:found?cart.lines.map(l=>l===found?line:l):[...cart.lines,line]});
    notify('');
  }
  return {cart,save,add,sending,send,message,notify};
}

export function Basket({order,api,refresh}){
  const [receipts,setReceipts]=useState(readReceipts);
  const {cart,save,sending,send,message,notify}=order;
  const total=cart.lines.reduce((sum,l)=>sum+Math.round(l.unitPrice*100)*l.quantity,0)/100;
  function quantity(id,n){
    const lines=cart.lines.map(l=>l.dishId===id?{...l,quantity:n}:l).filter(l=>l.quantity>0);
    save({...cart,lines});
  }
  async function checkout(e){
    e.preventDefault();
    if(sending||!cart.lines.length)return;
    send(true);notify('');
    try{
      const result=await api('orders','POST',{requestId:cart.id,tableNumber:Number(cart.table),
        items:cart.lines.map(({dishId,quantity,unitPrice})=>({dishId,quantity,unitPrice}))});
      const records=[{id:result.id,key:cart.id,table:cart.table,total:result.total},...receipts.filter(r=>r.id!==result.id)];
      try{sessionStorage.setItem(receiptsKey,JSON.stringify(records))}catch{}
      setReceipts(records);
      save({...cart,lines:[]});
      notify('Заказ №'+result.id+' отправлен менеджеру.');
    }catch(err){
      if(err.status===409){
        try{
          const updated=await refresh();
          const lines=cart.lines.flatMap(l=>{
            const item=updated.dishes.find(d=>d.id===l.dishId);
            return item?[{...l,name:item.name,unitPrice:item.final_price}]:[];
          });
          save({...cart,lines});
          notify('Меню изменилось. Проверьте состав и сумму заказа перед повторной отправкой.');
        }catch{notify('Меню временно недоступно. Корзина сохранена.')}
      }else notify('Не удалось подтвердить заказ. Повторите отправку, когда связь восстановится.');
    }finally{send(false)}
  }
  return <section id="basket"><h2>Ваш заказ</h2>{message&&<p role="status" className="notice">{message}</p>}
    {cart.lines.length===0?<p>Корзина пуста.</p>:<form onSubmit={checkout}>
    {cart.lines.map(l=><article key={l.dishId}><div><h3>{l.name}</h3><p>{money(l.unitPrice)} × {l.quantity}</p></div><div className="quantity">
      <button type="button" disabled={sending} aria-label={'Уменьшить количество: '+l.name} onClick={()=>quantity(l.dishId,l.quantity-1)}>−</button>
      <button type="button" disabled={sending||l.quantity>=99} aria-label={'Увеличить количество: '+l.name} onClick={()=>quantity(l.dishId,l.quantity+1)}>+</button>
      <button type="button" disabled={sending} onClick={()=>quantity(l.dishId,0)}>Убрать</button></div></article>)}
    <p><strong>Итого {money(total)}</strong></p>
    <label>Номер столика<input type="number" min="1" max="999" step="1" required disabled={sending} value={cart.table} onChange={e=>save({...cart,table:e.target.value})}/></label>
    <button disabled={sending}>{sending?'Отправляем…':'Отправить заказ'}</button></form>}
    {receipts.length>0&&<section><h2>Мои заказы</h2>{receipts.map(r=><GuestStatus key={r.id} receipt={r}/>)}</section>}</section>
}
export function IncomingOrders({orders,refresh,api}){
  const [pending,setPending]=useState(null),[error,setError]=useState('');
  async function next(order){
    setPending(order.id);setError('');
    try{await api('admin/orders/'+order.id+'/status','PUT',{status:advance[order.status][0]});await refresh()}
    catch(e){setError(e.status===409?'Статус уже изменился. Проверьте обновлённый список.':e.message);await refresh()}
    finally{setPending(null)}
  }
  return <section><h2>Заказы гостей</h2><button type="button" onClick={refresh}>Обновить заказы</button>
    {error&&<p role="status">{error}</p>}{!orders.length&&<p>Заказов пока нет.</p>}
    {orders.map(o=><article key={o.id}><div><h3>Заказ №{o.id} · Столик {o.table_number}</h3>
      <p>{new Date(o.created_at).toLocaleString('ru-RU')}</p>
      <ul>{o.items.map(l=><li key={l.dish_id}>{l.name} · {l.quantity} × {money(l.unit_price)}</li>)}</ul>
      <p>Статус: <strong>{stages[o.status]}</strong></p>{advance[o.status]&&<button disabled={pending!==null} onClick={()=>next(o)}>{advance[o.status][1]}</button>}</div><strong>{money(o.total)}</strong></article>)}</section>
}
