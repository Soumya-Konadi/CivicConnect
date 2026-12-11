import {useEffect,useState} from 'react';
import {api} from '../api';

export default function CategoryManagement(){
 const [categories,setCategories]=useState([]);
 const [form,setForm]=useState({name:'',description:''});
 const [editingId,setEditingId]=useState(null);
 const [error,setError]=useState('');
 const [message,setMessage]=useState('');
 const load=async()=>{try{const r=await api.get('/categories');setCategories(r.data);setError('')}catch(err){setError(err.response?.data?.error||'Unable to load categories')}};
 useEffect(()=>{
  let active=true;
  api.get('/categories').then(r=>{if(active)setCategories(r.data)}).catch(err=>{
   if(active)setError(err.response?.data?.error||'Unable to load categories');
  });
  return()=>{active=false};
 },[]);
 const submit=async e=>{
  e.preventDefault();
  setError('');
  setMessage('');
  try{
   if(editingId) await api.put(`/categories/${editingId}`,form);
   else await api.post('/categories',form);
   setForm({name:'',description:''});
   setEditingId(null);
   setMessage(editingId?'Category updated.':'Category created.');
   await load();
  }catch(err){
   setError(err.response?.data?.error||'Unable to save category');
  }
 };
 const edit=category=>{setEditingId(category.id);setForm({name:category.name,description:category.description||''});setMessage('')};
 const remove=async category=>{
  if(!window.confirm(`Delete category "${category.name}"?`))return;
  setError('');
  setMessage('');
  try{await api.delete(`/categories/${category.id}`);setMessage('Category deleted.');await load()}
  catch(err){setError(err.response?.data?.error||'Unable to delete category')}
 };
 const cancel=()=>{setEditingId(null);setForm({name:'',description:''});setError('')};
 return <div>
  <div className="page-heading"><div><span className="eyebrow">ISSUE CLASSIFICATION</span><h1>Category management</h1></div></div>
  {error&&<div className="alert error" role="alert">{error}</div>}
  {message&&<div className="alert success" role="status">{message}</div>}
  <form className="panel form-grid" onSubmit={submit}>
   <h2 className="span-2">{editingId?'Edit category':'Add category'}</h2>
   <label>Category name<input required maxLength={80} value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></label>
   <label>Description<input maxLength={255} value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></label>
   <div className="span-2 form-actions"><button className="btn primary">{editingId?'Save changes':'Add category'}</button>{editingId&&<button type="button" className="btn ghost" onClick={cancel}>Cancel</button>}</div>
  </form>
  <div className="panel table-wrap"><table><thead><tr><th>Category</th><th>Description</th><th>Actions</th></tr></thead><tbody>
   {categories.map(category=><tr key={category.id}><td>{category.name}</td><td>{category.description}</td><td><div className="toolbar"><button className="btn ghost small" onClick={()=>edit(category)}>Edit</button><button className="btn ghost small" onClick={()=>remove(category)}>Delete</button></div></td></tr>)}
  </tbody></table>{!categories.length&&<div className="empty"><h3>No categories found</h3></div>}</div>
 </div>
}
