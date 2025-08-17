import React from 'react';
import SiteList from './components/SiteList';
import Header from './components/Header';

const App: React.FC = () => {
  return (
    <div className="min-h-screen bg-gray-50">
      <Header />
      <main className="container mx-auto px-4 py-8">
        <SiteList />
      </main>
    </div>
  );
};

export default App;