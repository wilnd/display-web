import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import axios from '../lib/api';
import { Site } from '../lib/types';

const SiteFormPage: React.FC = () => {
  const { id } = useParams<{ id?: string }>();
  const navigate = useNavigate();
  const isEditing = !!id;
  
  const [site, setSite] = useState<Omit<Site, 'id' | 'totalVisits' | 'createdAt' | 'updatedAt'> & { id?: string }>({
    title: '',
    url: '',
    description: '',
    imageUrl: '',
    orderIndex: 0
  });
  
  const [loading, setLoading] = useState(false);
  const [fetchingOg, setFetchingOg] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (isEditing && id) {
      fetchSite(id);
    }
  }, [isEditing, id]);

  const fetchSite = (siteId: string) => {
    setLoading(true);
    axios.get(`/sites/${siteId}`)
      .then(response => {
        setSite(response.data);
      })
      .catch(error => {
        console.error('获取站点失败:', error);
        setError('获取站点失败');
      })
      .finally(() => {
        setLoading(false);
      });
  };

  const fetchOgMetadata = () => {
    if (!site.url) return;
    
    setFetchingOg(true);
    axios.get('/og', { params: { url: site.url } })
      .then(response => {
        if (response.data.success && response.data.data) {
          const data = response.data.data;
          setSite(prev => ({
            ...prev,
            title: prev.title || data.title || '',
            description: prev.description || data.description || '',
            imageUrl: prev.imageUrl || data.image || ''
          }));
        }
      })
      .catch(error => {
        console.error('获取 OG 信息失败:', error);
      })
      .finally(() => {
        setFetchingOg(false);
      });
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    const siteData = {
      title: site.title,
      url: site.url,
      description: site.description,
      imageUrl: site.imageUrl,
      orderIndex: site.orderIndex
    };

    if (isEditing) {
      axios.put(`/admin/sites/${id}`, siteData)
        .then(() => {
          navigate('/sites');
        })
        .catch(error => {
          console.error('更新站点失败:', error);
          setError('更新站点失败');
        })
        .finally(() => {
          setLoading(false);
        });
    } else {
      axios.post('/admin/sites', siteData)
        .then(() => {
          navigate('/sites');
        })
        .catch(error => {
          console.error('创建站点失败:', error);
          setError('创建站点失败');
        })
        .finally(() => {
          setLoading(false);
        });
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setSite(prev => ({ ...prev, [name]: value }));
  };

  if (loading && isEditing) {
    return <div className="text-center py-8">加载中...</div>;
  }

  return (
    <div>
      <h2 className="text-2xl font-bold text-gray-800 mb-6">
        {isEditing ? '编辑站点' : '添加站点'}
      </h2>
      
      {error && (
        <div className="bg-red-50 text-red-700 p-3 rounded mb-4">
          {error}
        </div>
      )}
      
      <form onSubmit={handleSubmit} className="bg-white p-6 rounded-lg shadow-md">
        <div className="mb-4">
          <label htmlFor="url" className="block text-gray-700 font-medium mb-2">
            网站地址 *
          </label>
          <div className="flex">
            <input
              type="url"
              id="url"
              name="url"
              className="flex-1 px-3 py-2 border border-gray-300 rounded-l-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              value={site.url}
              onChange={handleChange}
              required
            />
            <button
              type="button"
              className="bg-gray-200 text-gray-800 px-4 py-2 rounded-r-md hover:bg-gray-300 disabled:opacity-50"
              onClick={fetchOgMetadata}
              disabled={fetchingOg || !site.url}
            >
              {fetchingOg ? '获取中...' : '获取信息'}
            </button>
          </div>
        </div>
        
        <div className="mb-4">
          <label htmlFor="title" className="block text-gray-700 font-medium mb-2">
            标题 *
          </label>
          <input
            type="text"
            id="title"
            name="title"
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            value={site.title}
            onChange={handleChange}
            required
          />
        </div>
        
        <div className="mb-4">
          <label htmlFor="description" className="block text-gray-700 font-medium mb-2">
            描述
          </label>
          <textarea
            id="description"
            name="description"
            rows={3}
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            value={site.description}
            onChange={handleChange}
          />
        </div>
        
        <div className="mb-4">
          <label htmlFor="imageUrl" className="block text-gray-700 font-medium mb-2">
            封面图片地址
          </label>
          <input
            type="url"
            id="imageUrl"
            name="imageUrl"
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            value={site.imageUrl}
            onChange={handleChange}
          />
        </div>
        
        <div className="mb-6">
          <label htmlFor="orderIndex" className="block text-gray-700 font-medium mb-2">
            排序索引
          </label>
          <input
            type="number"
            id="orderIndex"
            name="orderIndex"
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            value={site.orderIndex}
            onChange={handleChange}
          />
        </div>
        
        <div className="flex justify-end space-x-3">
          <button
            type="button"
            className="px-4 py-2 text-gray-700 bg-gray-200 rounded-md hover:bg-gray-300"
            onClick={() => navigate('/sites')}
          >
            取消
          </button>
          <button
            type="submit"
            className="px-4 py-2 text-white bg-blue-600 rounded-md hover:bg-blue-700 disabled:opacity-50"
            disabled={loading}
          >
            {loading ? '保存中...' : '保存'}
          </button>
        </div>
      </form>
    </div>
  );
};

export default SiteFormPage;