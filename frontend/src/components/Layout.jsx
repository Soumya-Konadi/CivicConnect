import {Outlet,NavLink,useNavigate} from 'react-router-dom';
import {useAuth} from '../auth';
import {LayoutDashboard,FileText,PlusCircle,Bell,UserRound,LogOut,Users,ClipboardCheck,Menu,Tags} from 'lucide-react';
import {useEffect,useState} from 'react';
export default function Layout(){
 const {user,logout}=useAuth();const nav=useNavigate();const [open,setOpen]=useState(()=>window.innerWidth>900);
 useEffect(()=>{const resize=()=>setOpen(window.innerWidth>900);window.addEventListener('resize',resize);return()=>window.removeEventListener('resize',resize)},[]);
 const links=user?.role==='ADMIN'?[['/dashboard',LayoutDashboard,'Dashboard'],['/admin/complaints',ClipboardCheck,'Complaints'],['/admin/users',Users,'Users'],['/admin/categories',Tags,'Categories'],['/notifications',Bell,'Notifications'],['/profile',UserRound,'Profile']]
 :user?.role==='WORKER'?[['/dashboard',LayoutDashboard,'Dashboard'],['/worker/tasks',ClipboardCheck,'Assigned Tasks'],['/notifications',Bell,'Notifications'],['/profile',UserRound,'Profile']]
 :[['/dashboard',LayoutDashboard,'Dashboard'],['/report',PlusCircle,'Report Issue'],['/complaints',FileText,'My Complaints'],['/notifications',Bell,'Notifications'],['/profile',UserRound,'Profile']];
 return <div className="app-shell"><aside className={open?'sidebar':'sidebar collapsed'}><div className="brand"><span className="brand-mark">CC</span>{open&&<span>CivicConnect</span>}</div><nav>{links.map(([to,Icon,label])=><NavLink key={to} to={to}><Icon size={18}/>{open&&<span>{label}</span>}</NavLink>)}</nav></aside>
 <main><header className="topbar"><button className="icon-button" onClick={()=>setOpen(!open)}><Menu size={20}/></button><div className="topbar-user"><span>{user?.name}</span><button className="icon-button" onClick={()=>{logout();nav('/');}} title="Logout"><LogOut size={18}/></button></div></header><div className="content"><Outlet/></div></main></div>;
}
