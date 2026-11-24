import { Outlet } from 'react-router-dom';
import AppHeader from '../components/AppHeader';
import AppFooter from '../components/AppFooter';

// Üst menü ve alt bilgi her sayfada sabit; <Outlet /> yerine o anki sayfa yerleşir.
export default function AppLayout() {
  return (
    <>
      <AppHeader />
      <main>
        <Outlet />
      </main>
      <AppFooter />
    </>
  );
}
