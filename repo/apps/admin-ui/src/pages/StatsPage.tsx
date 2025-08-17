import React, { useState, useEffect } from 'react';
import axios from '../lib/api';
import { Site, SiteStats } from '../lib/types';

const StatsPage: React.FC = () => {
  const [portalViews, setPortalViews] = useState(0);
  const [siteStats, setSiteStats] = useState<SiteStats>({});
  const [sites, setSites] = useState<Site[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchStats();
    fetchSites();
  }, []);

  const fetchStats = () => {
    axios.get('/stats')
      .then(response => {
        setPortalViews(response.data.portalViews || 0);
        setSiteStats(response.data.siteCounts || {});
      })
      .catch(error => {
        console.error('获取统计信息失败:', error);
      });
  };

  const fetchSites = () => {
    axios.get('/sites?limit=100')
      .then(response => {
        setSites(response.data.content || response.data);
      })
      .catch(error => {
        console.error('获取站点列表失败:', error);
      })
      .finally(() => {
        setLoading(false);
      });
  };

  // 按访问量排序站点
  const sortedSites = [...sites].sort((a, b) => {
    const countA = siteStats[a.id] || 0;
    const countB = siteStats[b.id] || 0;
    return countB - countA;
  });

  if (loading) {
    return <div className="text-center py-8">加载中...</div>;
  }

  return (
    <div>
      <h2 className="text-2xl font-bold text-gray-800 mb-6">统计信息</h2>
      
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="bg-white p-6 rounded-lg shadow-md">
          <h3 className="text-lg font-medium text-gray-800 mb-2">整站访问量</h3>
          <p className="text-3xl font-bold text-blue-600">{portalViews.toLocaleString()}</p>
        </div>
        
        <div className="bg-white p-6 rounded-lg shadow-md">
          <h3 className="text-lg font-medium text-gray-800 mb-2">站点总数</h3>
          <p className="text-3xl font-bold text-green-600">{sites.length}</p>
        </div>
        
        <div className="bg-white p-6 rounded-lg shadow-md">
          <h3 className="text-lg font-medium text-gray-800 mb-2">热门站点</h3>
          <p className="text-3xl font-bold text-purple-600">
            {sortedSites.length > 0 ? siteStats[sortedSites[0].id]?.toLocaleString() || 0 : 0}
          </p>
        </div>
      </div>
      
      <div className="bg-white rounded-lg shadow-md overflow-hidden">
        <div className="px-6 py-4 border-b border-gray-100">
          <h3 className="text-lg font-medium text-gray-800">站点访问排行</h3>
        </div>
        
        <div className="divide-y divide-gray-100">
          {sortedSites.map((site, index) => {
            const visits = siteStats[site.id] || 0;
            return (
              <div key={site.id} className="px-6 py-4 flex items-center">
                <div className="w-8 text-lg font-bold text-gray-400">
                  #{index + 1}
                </div>
                <div className="ml-4 flex-1">
                  <h4 className="font-medium text-gray-800">{site.title}</h4>
                  <p className="text-sm text-gray-600 truncate">{site.url}</p>
                </div>
                <div className="text-right">
                  <p className="font-medium text-gray-800">{visits.toLocaleString()}</p>
                  <p className="text-sm text-gray-600">次访问</p>
                </div>
              </div>
            );
          })}
          
          {sortedSites.length === 0 && (
            <div className="px-6 py-8 text-center text-gray-500">
              暂无站点数据
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default StatsPage;