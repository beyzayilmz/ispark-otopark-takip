import './AppFooter.css';

// Kullandığımız verilerin kaynağını belirtiyoruz (atıf).
export default function AppFooter() {
  return (
    <footer className="app-footer">
      <p>
        Otopark ve doluluk verisi:{' '}
        <a href="https://data.ibb.gov.tr" target="_blank" rel="noopener noreferrer">
          İBB Açık Veri Portalı
        </a>{' '}
        · İSPARK API
      </p>
      <p>
        Harita verisi: ©{' '}
        <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener noreferrer">
          OpenStreetMap katkıcıları
        </a>{' '}
        (ODbL)
      </p>
    </footer>
  );
}
