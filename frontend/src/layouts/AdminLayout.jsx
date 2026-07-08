import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Sidebar from '../components/Sidebar';
import Icon from '../components/ui/Icon';

// layout admin panela: fiksna bočna navigacija + skrolabilni sadržaj;
// na malim ekranima sidebar postaje drawer preko hamburger dugmeta
export default function AdminLayout() {
  const [drawer, setDrawer] = useState(false);

  return (
    <div className="h-screen flex overflow-hidden bg-background text-on-background antialiased">
      {/* Sidebar — desktop */}
      <div className="hidden md:flex h-full">
        <Sidebar />
      </div>

      {/* Sidebar — mobilni drawer */}
      {drawer && (
        <div className="fixed inset-0 z-50 md:hidden">
          <div
            className="absolute inset-0 bg-black/40"
            onClick={() => setDrawer(false)}
            aria-hidden="true"
          />
          <div className="absolute left-0 top-0 h-full">
            <Sidebar onNavigate={() => setDrawer(false)} />
          </div>
        </div>
      )}

      {/* Glavni deo */}
      <div className="flex-1 flex flex-col h-full overflow-hidden">
        {/* Mobilna traka sa hamburgerom */}
        <div className="md:hidden bg-surface-container-lowest border-b border-outline-variant px-gutter h-16 flex items-center gap-sm shrink-0">
          <button
            className="text-primary p-xs rounded-full hover:bg-surface-container-low transition-colors"
            aria-label="Meni"
            onClick={() => setDrawer(true)}
          >
            <Icon name="menu" />
          </button>
          <span className="font-headline-md text-headline-md font-bold text-primary">FON</span>
          <span className="font-caption text-caption text-on-surface-variant">Admin</span>
        </div>

        <div className="flex-1 overflow-y-auto">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
