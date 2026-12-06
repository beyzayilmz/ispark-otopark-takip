import { useEffect, useMemo, useRef, useState } from 'react';
import { addFavorite, getFavoriteIds, getParkingLots, removeFavorite } from '../api/client';
import { isLoggedIn } from '../utils/auth';
import ParkingLotCard from './ParkingLotCard';
import './SelectedDistrictCard.css';

/**
 * Haritada seçilen ilçenin özet kartı. Karta tıklanınca açılır ve
 * o ilçedeki İSPARK otoparklarını backend'den çekip listeler.
 *
 * props:
 *  - name:    haritadaki ilçe adı (örn. "Eyüpsultan")
 *  - apiName: backend'e gönderilecek ad (örn. "Eyüp")
 *  - stat:    /api/districts'ten gelen özet (yoksa null)
 */
export default function SelectedDistrictCard({ name, apiName, stat }) {
  const [expanded, setExpanded] = useState(false);
  const [lots, setLots] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [type, setType] = useState('Tümü');
  const [onlyAvailable, setOnlyAvailable] = useState(false);
  const listRef = useRef(null);

  const [favIds, setFavIds] = useState(() => new Set());

  // Giriş yapılmışsa favori otopark id'lerini bir kez çek
  useEffect(() => {
    if (!isLoggedIn()) return;
    let cancelled = false;
    getFavoriteIds()
        .then((ids) => { if (!cancelled) setFavIds(new Set(ids)); })
        .catch(() => {});
    return () => { cancelled = true; };
  }, []);

  // İyimser güncelleme: önce ekranda değiştir, istek başarısız olursa geri al
  const toggleFavorite = async (lot) => {
    const wasFavorite = favIds.has(lot.id);
    const flip = (add) => setFavIds((prev) => {
      const next = new Set(prev);
      if (add) next.add(lot.id); else next.delete(lot.id);
      return next;
    });

    flip(!wasFavorite);
    try {
      if (wasFavorite) await removeFavorite(lot.id);
      else await addFavorite(lot.id);
    } catch {
      flip(wasFavorite);
    }
  };

  // Kart açıldığında (ve ilçe değiştiğinde) otoparkları çek
  useEffect(() => {
    if (!expanded || !stat) return;
    let cancelled = false;
    setLoading(true);
    setError(null);
    getParkingLots({ district: apiName })
      .then((data) => { if (!cancelled) setLots(data); })
      .catch(() => { if (!cancelled) setError('Otoparklar yüklenemedi.'); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [expanded, apiName, stat]);

  // Açılınca listeyi görünür alana kaydır
  useEffect(() => {
    if (expanded && listRef.current) {
      listRef.current.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }, [expanded]);

  // Filtre seçenekleri gelen veriden türetilir: "Açık Otopark", "Kapalı Otopark"...
  const types = useMemo(
    () => ['Tümü', ...new Set(lots.map((l) => l.type).filter(Boolean))],
    [lots],
  );

  const visibleLots = useMemo(
    () => lots.filter((l) =>
      (type === 'Tümü' || l.type === type) && (!onlyAvailable || l.emptyCapacity > 0)),
    [lots, type, onlyAvailable],
  );

  return (
    <div className={'card selected-district' + (expanded ? ' is-expanded' : '')} aria-live="polite">
      <button
        type="button"
        className="selected-district__toggle"
        aria-expanded={expanded}
        aria-controls="district-lots"
        disabled={!stat}
        onClick={() => setExpanded((v) => !v)}
      >
        <div className="selected-district__info">
          <p className="eyebrow">Seçili ilçe</p>
          <h2>{name}</h2>
          {stat ? (
            <p className="muted">
              {stat.lotCount} otopark · {stat.emptyCapacity.toLocaleString('tr-TR')} boş yer ·{' '}
              {stat.capacity.toLocaleString('tr-TR')} kapasite
            </p>
          ) : (
            <p className="muted">Bu ilçede İSPARK'a ait otopark bulunmuyor.</p>
          )}
        </div>

        {stat && (
          <div className="selected-district__occ">
            <div className="selected-district__occ-head">
              <span className="muted">Doluluk</span>
              <strong>%{stat.occupancyPercent}</strong>
            </div>
            <div className="occ-bar"><span style={{ width: `${stat.occupancyPercent}%` }} /></div>
            <span className="selected-district__hint">
              {expanded ? 'Listeyi gizle' : 'Otoparkları göster'}
              <svg aria-hidden="true" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                   strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"
                   className={expanded ? 'chev is-up' : 'chev'}>
                <path d="M6 9l6 6 6-6" />
              </svg>
            </span>
          </div>
        )}
      </button>

      {expanded && (
        <div id="district-lots" className="district-lots" ref={listRef}>
          <div className="district-lots__filters">
            <div role="group" aria-label="Otopark türü" className="chips">
              {types.map((t) => (
                <button
                  key={t}
                  type="button"
                  className={'chip' + (type === t ? ' is-active' : '')}
                  aria-pressed={type === t}
                  onClick={() => setType(t)}
                >
                  {t}
                </button>
              ))}
            </div>
            <label className="toggle">
              <input
                type="checkbox"
                checked={onlyAvailable}
                onChange={(e) => setOnlyAvailable(e.target.checked)}
              />
              Sadece boş yeri olanlar
            </label>
          </div>

          {loading && <p className="muted">Otoparklar yükleniyor…</p>}
          {error && <p role="alert" className="error-text">{error}</p>}

          {!loading && !error && (
            <>
              <p className="muted district-lots__count">
                {visibleLots.length} otopark · en çok boş yeri olan en üstte
              </p>
              <ul className="district-lots__grid">
                {visibleLots.map((lot) => (
                    <li key={lot.id}>
                      <ParkingLotCard lot={lot} isFavorite={favIds.has(lot.id)} onToggleFavorite={toggleFavorite} />
                    </li>
                ))}
              </ul>
              {visibleLots.length === 0 && (
                <p className="muted">Bu filtrelerle otopark bulunamadı.</p>
              )}
            </>
          )}
        </div>
      )}
    </div>
  );
}
