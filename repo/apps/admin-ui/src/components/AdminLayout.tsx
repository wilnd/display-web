import React from 'react';
import { Outlet, Link, useNavigate } from 'react-router-dom';
import axios from '../lib/api';

interface AdminLayoutProps {
  isLoggedIn: boolean;
  setIsLoggedIn: (loggedIn: boolean) => void;
}

const AdminLayout: React.FC<AdminLayoutProps> = ({ isLoggedIn, setIsLoggedIn }) => {
  const navigate = useNavigate();

  const handleLogout = () => {
    axios.post('/auth/logout')
      .then(() => {
        setIsLoggedIn(false);
        navigate('/login');
      })
      .catch(error => {
        console.error('登出失败:', error);
      });
  };

  if (!isLoggedIn) {
    navigate('/login');
    return null;
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white shadow">
        <div className="container mx-auto px-4 py-4">
          <div className="flex justify-between items-center">
            <h1 className="text-xl font-bold text-gray-800">网址整合墙 - 管理后台</h1>
            <div className="flex items-center space-x-4">
              <Link to="/sites" className="text-gray-600 hover:text-gray-900">站点管理</Link>
              <Link to="/stats" className="text-gray-600 hover:text-gray-900">统计</Link>
              <button 
                onClick={handleLogout}
                className="text-gray-600 hover:text-gray-900"
              >
                退出登录
              </button>
            </div>
          </div>
        </div>
      </header>
      
      <main className="container mx-auto px-4 py-8">
        <Outlet />
      </main>
    </div>
  );
};

export default AdminLayout;