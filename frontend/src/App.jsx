import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { lazy, Suspense } from 'react';
import { AuthProvider } from './context/AuthContext';
import { useAuth } from './auth';
import Layout from './components/Layout';
import Landing from './pages/Landing';
import Login from './pages/Login';
import Register from './pages/Register';
import './App.css';

const CitizenDashboard = lazy(() => import('./pages/CitizenDashboard'));
const ReportComplaint = lazy(() => import('./pages/ReportComplaint'));
const MyComplaints = lazy(() => import('./pages/MyComplaints'));
const ComplaintDetails = lazy(() => import('./pages/ComplaintDetails'));
const AdminDashboard = lazy(() => import('./pages/AdminDashboard'));
const ComplaintManagement = lazy(() => import('./pages/ComplaintManagement'));
const UserManagement = lazy(() => import('./pages/UserManagement'));
const CategoryManagement = lazy(() => import('./pages/CategoryManagement'));
const WorkerDashboard = lazy(() => import('./pages/WorkerDashboard'));
const Notifications = lazy(() => import('./pages/Notifications'));
const Profile = lazy(() => import('./pages/Profile'));

function Protected({children,roles}) {
  const {user,loading}=useAuth();
  if(loading) return <div className="loading">Loading...</div>;
  if(!user) return <Navigate to="/login" replace />;
  if(roles&&!roles.includes(user.role)) return <Navigate to="/dashboard" replace />;
  return children;
}
function DashboardRouter(){const {user}=useAuth(); if(user?.role==='ADMIN')return <AdminDashboard/>;if(user?.role==='WORKER')return <WorkerDashboard/>;return <CitizenDashboard/>;}
export default function App(){
 return <AuthProvider><BrowserRouter><Suspense fallback={<div className="loading">Loading...</div>}><Routes>
  <Route path="/" element={<Landing/>}/><Route path="/login" element={<Login/>}/><Route path="/register" element={<Register/>}/>
  <Route element={<Protected><Layout/></Protected>}>
   <Route path="/dashboard" element={<DashboardRouter/>}/>
   <Route path="/report" element={<Protected roles={['CITIZEN']}><ReportComplaint/></Protected>}/>
   <Route path="/complaints" element={<Protected roles={['CITIZEN']}><MyComplaints/></Protected>}/>
   <Route path="/complaints/:id" element={<ComplaintDetails/>}/>
   <Route path="/admin/complaints" element={<Protected roles={['ADMIN']}><ComplaintManagement/></Protected>}/>
   <Route path="/admin/users" element={<Protected roles={['ADMIN']}><UserManagement/></Protected>}/>
   <Route path="/admin/categories" element={<Protected roles={['ADMIN']}><CategoryManagement/></Protected>}/>
   <Route path="/worker/tasks" element={<Protected roles={['WORKER']}><WorkerDashboard/></Protected>}/>
   <Route path="/notifications" element={<Notifications/>}/><Route path="/profile" element={<Profile/>}/>
  </Route>
  <Route path="*" element={<Navigate to="/" replace/>}/>
 </Routes></Suspense></BrowserRouter></AuthProvider>
}
