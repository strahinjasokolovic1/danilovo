import { Outlet } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';

// layout za javne i kandidatske strane: gornja navigacija + sadržaj + podnožje
export default function PublicLayout() {
  return (
    <div className="min-h-screen flex flex-col bg-background">
      <div className="print:hidden">
        <Navbar />
      </div>
      <main className="flex-grow w-full">
        <Outlet />
      </main>
      <div className="print:hidden">
        <Footer />
      </div>
    </div>
  );
}
