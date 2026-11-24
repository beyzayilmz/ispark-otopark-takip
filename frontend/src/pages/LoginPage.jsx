import { Link } from 'react-router-dom';
import Logo from '../components/Logo';

export default function LoginPage() {
  return (
    <section className="container">
      <Logo />
      <h1 className="page-title" style={{ marginTop: 32 }}>Giriş ekranı</h1>
      <p className="muted">Fotoğraflı ve bulanık panelli tasarım 2. parçada gelecek.</p>
      <Link to="/harita" className="btn btn-primary">Haritaya git</Link>
    </section>
  );
}
