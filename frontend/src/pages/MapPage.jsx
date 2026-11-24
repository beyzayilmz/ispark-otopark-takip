import { useEffect, useMemo, useState } from 'react';
import { getDistricts } from '../api/client';
import DistrictMap from '../components/DistrictMap';
import SelectedDistrictCard from '../components/SelectedDistrictCard';
import geo from '../data/istanbul-districts.json';
import { normalizeTr } from '../utils/text';
import './MapPage.css';

// İSPARK bazı ilçeleri haritadaki resmi adından farklı yazıyor.
const NAME_ALIASES = { 'Eyüp': 'Eyüpsultan' };
const toMapName = (name) => NAME_ALIASES[name] ?? name;

const ALL_DISTRICTS = geo.districts
  .map((d) => d.name)
  .sort((a, b) => a.localeCompare(b, 'tr'));

export default function MapPage() {
  const [districts, setDistricts] = useState([]);
  const [error, setError] = useState(null);
  const [selected, setSelected] = useState(null);
  const [query, setQuery] = useState('');

  // 1) Sayfa açılınca ilçe özetlerini backend'den çek
  useEffect(() => {
    let cancelled = false;
    getDistricts()
      .then((data) => { if (!cancelled) setDistricts(data); })
      .catch(() => { if (!cancelled) setError('Doluluk verisi alınamadı. Backend çalışıyor mu?'); });
    return () => { cancelled = true; };
  }, []);

  // 2) API listesini harita adına göre sözlüğe çevir: { "Kadıköy": {...} }
  const stats = useMemo(
    () => Object.fromEntries(districts.map((d) => [toMapName(d.name), d])),
    [districts],
  );

  // 3) Arama kutusuna yazılana göre eşleşen ilçeler (sadece query değişince yeniden hesaplanır)
  const matches = useMemo(() => {
    const q = normalizeTr(query.trim());
    if (!q) return [];
    return ALL_DISTRICTS.filter((name) => normalizeTr(name).includes(q));
  }, [query]);

  const matchSet = useMemo(() => new Set(matches), [matches]);

  const choose = (name) => {
    setSelected(name);
    setQuery('');
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (matches.length > 0) choose(matches[0]);
  };

  const sel = selected ? stats[selected] : null;

  return (
    <div className="map-page">
      <div className="map-page__blobs" aria-hidden="true">
        <span className="blob blob--a" />
        <span className="blob blob--b" />
        <span className="blob blob--c" />
        <span className="blob blob--d" />
      </div>

      <section className="map-page__content">
        <header className="map-page__head">
          <p className="eyebrow">İstanbul otopark haritası</p>
          <h1 className="page-title">Hangi ilçede park edeceksin?</h1>
          <p className="muted">Haritadan bir ilçeye tıkla ya da aşağıdan ara.</p>
        </header>

        <div className="map-card">
          <DistrictMap stats={stats} selected={selected} matches={matchSet} onSelect={choose} />
        </div>

        <form className="district-search" role="search" onSubmit={handleSubmit}>
          <label htmlFor="district-query" className="district-search__label">İlçe ara</label>
          <div className="district-search__box">
            <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                 strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="11" cy="11" r="7" /><path d="M20 20l-3.5-3.5" />
            </svg>
            <input
              id="district-query"
              type="search"
              autoComplete="off"
              placeholder="Örn. Kadıköy, Beşiktaş…"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
          </div>

          {query.trim() && (
            <ul className="district-search__results" aria-label="Arama sonuçları">
              {matches.length === 0 && <li className="muted district-search__empty">Eşleşen ilçe yok</li>}
              {matches.slice(0, 6).map((name) => (
                <li key={name}>
                  <button type="button" onClick={() => choose(name)}>
                    <span>{name}</span>
                    <span className="muted">
                      {stats[name] ? `${stats[name].emptyCapacity.toLocaleString('tr-TR')} boş yer` : 'Otopark yok'}
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </form>

        {error && <p role="alert" className="error-text map-page__error">{error}</p>}

        {selected && (
          <SelectedDistrictCard
            key={selected}
            name={selected}
            apiName={sel?.name ?? selected}
            stat={sel}
          />
        )}
      </section>
    </div>
  );
}
