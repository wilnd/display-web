import React, { useState, useEffect } from 'react';
import axios from 'axios';

const Header: React.FC = () => {
  const [portalViews, setPortalViews] = useState(0);

  useEffect(() => {
    // 获取整站访问量
    axios.get('/api/stats')
      .then(response => {
        setPortalViews(response.data.portalViews || 0);
      })
      .catch(error => {
        console.error('获取统计信息失败:', error);
      });
  }, []);

  return (
    <header className="bg-white shadow">
      <div className="container mx-auto px-4 py-6">
        <div className="flex justify-between items-center">
          <h1 className="text-2xl font-bold text-gray-800">网址整合墙</h1>
          <div className="text-sm text-gray-600">
            累计访问量: {portalViews.toLocaleString()}
          </div>
        </div>
      </div>
    </header>
  );
};

export default Header;