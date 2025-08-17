import React from 'react';
import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import { Link } from 'react-router-dom';
import { Site } from '../lib/types';

interface SortableSiteCardProps {
  site: Site;
  onDelete: (id: string) => void;
}

const SortableSiteCard: React.FC<SortableSiteCardProps> = ({ site, onDelete }) => {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({ id: site.id });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    opacity: isDragging ? 0.5 : 1,
  };

  return (
    <div 
      ref={setNodeRef}
      style={style}
      className="bg-white rounded-lg shadow-md overflow-hidden"
    >
      <div className="p-4 border-b border-gray-100">
        <div className="flex justify-between items-start">
          <h3 className="text-lg font-semibold text-gray-800 truncate">{site.title}</h3>
          <button
            {...attributes}
            {...listeners}
            className="cursor-move text-gray-400 hover:text-gray-600 ml-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-11a1 1 0 10-2 0v2H7a1 1 0 100 2h2v2a1 1 0 102 0v-2h2a1 1 0 100-2h-2V7z" clipRule="evenodd" />
            </svg>
          </button>
        </div>
        {site.url && (
          <p className="mt-1 text-sm text-gray-600 truncate">
            <a href={site.url} target="_blank" rel="noopener noreferrer" className="hover:underline">
              {site.url}
            </a>
          </p>
        )}
        {site.description && (
          <p className="mt-2 text-sm text-gray-600 line-clamp-2">{site.description}</p>
        )}
        <div className="mt-2 text-xs text-gray-500">
          访问量: {site.totalVisits?.toLocaleString() || 0}
        </div>
      </div>
      
      <div className="p-4 bg-gray-50 flex justify-end space-x-2">
        <Link 
          to={`/sites/${site.id}/edit`}
          className="text-blue-600 hover:text-blue-800 text-sm"
        >
          编辑
        </Link>
        <button
          onClick={() => onDelete(site.id)}
          className="text-red-600 hover:text-red-800 text-sm"
        >
          删除
        </button>
      </div>
    </div>
  );
};

export default SortableSiteCard;