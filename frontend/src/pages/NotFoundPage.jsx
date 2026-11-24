import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <section className="container">
      <p className="eyebrow">404</p>
      <h1 className="page-title">Aradığın sayfa bulunamadı</h1>
      <p className="muted">Adres yanlış yazılmış ya da sayfa kaldırılmış olabilir.</p>
      <Link to="/harita" className="btn btn-primary">Haritaya dön</Link>
    </section>
  );
}
