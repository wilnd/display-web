import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import LoginPage from './pages/LoginPage';
import AdminLayout from './components/AdminLayout';
import SiteListPage from './pages/SiteListPage';
import SiteFormPage from './pages/SiteFormPage';
import StatsPage from './pages/StatsPage';
import axios from './lib/api';

const App: React.FC = () => {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // 检查用户登录状态
    axios.get('/auth/me')
      .then(response => {
        setIsLoggedIn(response.data.authenticated || false);
      })
      .catch(() => {
        setIsLoggedIn(false);
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  if (loading) {
    return <div className="min-h-screen flex items-center justify-center">加载中...</div>;
  }

  return (
    <Router>
      <Routes>
        <Route path="/login" element={<LoginPage setIsLoggedIn={setIsLoggedIn} />} />
        <Route path="/" element={<AdminLayout isLoggedIn={isLoggedIn} setIsLoggedIn={setIsLoggedIn} />}>
          <Route index element={<Navigate to="/sites" />} />
          <Route path="/sites" element={<SiteListPage />} />
          <Route path="/sites/new" element={<SiteFormPage />} />
          <Route path="/sites/:id/edit" element={<SiteFormPage />} />
          <Route path="/stats" element={<StatsPage />} />
        </Route>
      </Routes>
    </Router>
  );
};

export default App;