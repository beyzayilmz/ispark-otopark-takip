import { Navigate, Route, Routes } from 'react-router-dom';
import AppLayout from './layouts/AppLayout';
import LoginPage from './pages/LoginPage';
import MapPage from './pages/MapPage';
import PlaceholderPage from './pages/PlaceholderPage';
import NotFoundPage from './pages/NotFoundPage';

export default function App() {
  return (
    <Routes>
      {/* Giriş ekranı tam sayfa: üst menü yok */}
      <Route path="/giris" element={<LoginPage />} />

      {/* Bu gruptaki sayfalar AppLayout'un <Outlet />'ine yerleşir */}
      <Route element={<AppLayout />}>
        <Route path="/" element={<Navigate to="/harita" replace />} />
        <Route path="/harita" element={<MapPage />} />
        <Route path="/rezervasyonlarim" element={<PlaceholderPage title="Rezervasyonlarım" />} />
        <Route path="/araclarim" element={<PlaceholderPage title="Araçlarım" />} />
        <Route path="/favorilerim" element={<PlaceholderPage title="Favorilerim" />} />
        <Route path="/abonelik" element={<PlaceholderPage title="Abonelik" />} />
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
