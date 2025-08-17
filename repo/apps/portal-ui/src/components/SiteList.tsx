import React, { useState, useEffect, useCallback } from 'react';
import axios from 'axios';
import SiteCard from './SiteCard';
import { Site } from '../lib/types';

const SiteList: React.FC = () => {
  const [sites, setSites] = useState<Site[]>([]);
  const [loading, setLoading] = useState(false);
  const [offset, setOffset] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');

  const fetchSites = useCallback(async () => {
    if (loading) return;
    
    setLoading(true);
    try {
      const response = await axios.get('/api/sites', {
        params: {
          offset,
          limit: 30,
          q: searchQuery
        }
      });
      
      const newSites = response.data.content || response.data;
      if (offset === 0) {
        setSites(newSites);
      } else {
        setSites(prev => [...prev, ...newSites]);
      }
      
      setHasMore(newSites.length === 30);
    } catch (error) {
      console.error('获取站点列表失败:', error);
    } finally {
      setLoading(false);
    }
  }, [offset, searchQuery, loading]);

  useEffect(() => {
    fetchSites();
  }, [fetchSites]);

  const handleSearch = (query: string) => {
    setSearchQuery(query);
    setOffset(0);
    setHasMore(true);
  };

  const handleScroll = useCallback(() => {
    if (loading || !hasMore) return;
    
    const scrollTop = document.documentElement.scrollTop;
    const scrollHeight = document.documentElement.scrollHeight;
    const clientHeight = document.documentElement.clientHeight;
    
    if (scrollTop + clientHeight >= scrollHeight - 100) {
      setOffset(prev => prev + 30);
    }
  }, [loading, hasMore]);

  useEffect(() => {
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, [handleScroll]);

  return (
    <div>
      <div className="mb-6">
        <input
          type="text"
          placeholder="搜索站点..."
          className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
          value={searchQuery}
          onChange={(e) => handleSearch(e.target.value)}
        />
      </div>
      
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {sites.map(site => (
          <SiteCard key={site.id} site={site} />
        ))}
      </div>
      
      {loading && (
        <div className="text-center py-8">
          <div className="inline-block animate-spin rounded-full h-8 w-8 border-t-2 border-b-2 border-blue-500"></div>
        </div>
      )}
      
      {!hasMore && sites.length > 0 && (
        <div className="text-center py-8 text-gray-500">
          没有更多站点了
        </div>
      )}
    </div>
  );
};

export default SiteList;