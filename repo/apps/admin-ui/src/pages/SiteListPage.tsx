import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { DndContext, closestCenter } from '@dnd-kit/core';
import { arrayMove, SortableContext, rectSortingStrategy } from '@dnd-kit/sortable';
import axios from '../lib/api';
import { Site } from '../lib/types';
import SortableSiteCard from '../components/SortableSiteCard';

const SiteListPage: React.FC = () => {
  const [sites, setSites] = useState<Site[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchSites();
  }, []);

  const fetchSites = () => {
    setLoading(true);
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

  const handleDragEnd = (event: any) => {
    const { active, over } = event;

    if (active.id !== over.id) {
      setSites((items) => {
        const oldIndex = items.findIndex(item => item.id === active.id);
        const newIndex = items.findIndex(item => item.id === over.id);
        
        const newItems = arrayMove(items, oldIndex, newIndex);
        
        // 更新排序
        updateSiteOrders(newItems);
        
        return newItems;
      });
    }
  };

  const updateSiteOrders = (sites: Site[]) => {
    const orders = sites.map((site, index) => ({
      id: site.id,
      orderIndex: index
    }));
    
    axios.patch('/admin/sites/reorder', orders)
      .catch(error => {
        console.error('更新排序失败:', error);
        // 如果更新失败，重新获取数据
        fetchSites();
      });
  };

  const handleDelete = (id: string) => {
    if (window.confirm('确定要删除这个站点吗？')) {
      axios.delete(`/admin/sites/${id}`)
        .then(() => {
          setSites(sites.filter(site => site.id !== id));
        })
        .catch(error => {
          console.error('删除站点失败:', error);
        });
    }
  };

  if (loading) {
    return <div className="text-center py-8">加载中...</div>;
  }

  return (
    <div>
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-2xl font-bold text-gray-800">站点管理</h2>
        <Link 
          to="/sites/new" 
          className="bg-blue-600 text-white py-2 px-4 rounded-md hover:bg-blue-700"
        >
          添加站点
        </Link>
      </div>
      
      <DndContext collisionDetection={closestCenter} onDragEnd={handleDragEnd}>
        <SortableContext items={sites.map(s => s.id)} strategy={rectSortingStrategy}>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {sites.map(site => (
              <SortableSiteCard 
                key={site.id} 
                site={site} 
                onDelete={handleDelete}
              />
            ))}
          </div>
        </SortableContext>
      </DndContext>
      
      {sites.length === 0 && (
        <div className="text-center py-8 text-gray-500">
          暂无站点，请添加第一个站点
        </div>
      )}
    </div>
  );
};

export default SiteListPage;