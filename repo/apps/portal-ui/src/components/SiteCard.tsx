import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Site } from '../lib/types';

interface SiteCardProps {
  site: Site;
}

const SiteCard: React.FC<SiteCardProps> = ({ site }) => {
  const [showIframe, setShowIframe] = useState(true);
  const [iframeLoaded, setIframeLoaded] = useState(false);
  const [faviconUrl, setFaviconUrl] = useState('');

  // 获取 favicon
  useEffect(() => {
    if (site.url) {
      try {
        const url = new URL(site.url);
        setFaviconUrl(`https://www.google.com/s2/favicons?domain=${url.hostname}&sz=32`);
      } catch (e) {
        console.error('解析 URL 失败:', e);
      }
    }
  }, [site.url]);

  // iframe 超时处理
  useEffect(() => {
    if (showIframe && site.url) {
      const timer = setTimeout(() => {
        if (!iframeLoaded) {
          setShowIframe(false);
        }
      }, 1500); // 1.5 秒超时

      return () => clearTimeout(timer);
    }
  }, [showIframe, iframeLoaded, site.url]);

  const handleVisit = () => {
    // 在新标签页打开链接
    window.open(site.url, '_blank');
    
    // 记录访问
    axios.post(`/api/sites/${site.id}/visit`)
      .catch(error => {
        console.error('记录访问失败:', error);
      });
  };

  return (
    <div 
      className="bg-white rounded-2xl shadow-lg overflow-hidden hover:shadow-xl transition-shadow duration-300 cursor-pointer"
      onClick={handleVisit}
    >
      <div className="p-4 border-b border-gray-100">
        <div className="flex items-center">
          {faviconUrl && (
            <img 
              src={faviconUrl} 
              alt="favicon" 
              className="w-6 h-6 mr-2"
              onError={() => setFaviconUrl('')}
            />
          )}
          <h3 className="text-lg font-semibold text-gray-800 truncate">{site.title}</h3>
        </div>
        {site.description && (
          <p className="mt-2 text-sm text-gray-600 line-clamp-2">{site.description}</p>
        )}
        <div className="mt-2 text-xs text-gray-500">
          访问量: {site.totalVisits?.toLocaleString() || 0}
        </div>
      </div>
      
      <div className="relative bg-gray-100" style={{ height: '200px' }}>
        {showIframe && site.url ? (
          <iframe
            src={site.url}
            className={`w-full h-full ${iframeLoaded ? 'block' : 'hidden'}`}
            onLoad={() => setIframeLoaded(true)}
            sandbox="allow-scripts allow-same-origin"
            title={`preview-${site.id}`}
          />
        ) : null}
        
        {!showIframe || !iframeLoaded ? (
          <div className="w-full h-full flex items-center justify-center">
            {site.imageUrl ? (
              <img 
                src={site.imageUrl} 
                alt={site.title}
                className="w-full h-full object-cover"
              />
            ) : (
              <div className="text-gray-400 text-center">
                <div className="text-4xl mb-2">🔗</div>
                <div>点击访问网站</div>
              </div>
            )}
          </div>
        ) : null}
      </div>
    </div>
  );
};

export default SiteCard;