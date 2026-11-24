import { useState } from 'react';
import geo from '../data/istanbul-districts.json';
import './DistrictMap.css';

// Küçük ilçelerin adları haritada üst üste binmesin diye sadece büyük ilçelere yazı koyuyoruz.
// Küçük ilçelerin adı fareyle üzerine gelince kutucukta görünür.
const LABEL_MIN_AREA = 2300;

function describe(name, stat) {
  if (!stat) return `${name}: İSPARK otoparkı yok`;
  return `${name}: ${stat.lotCount} otopark, ${stat.emptyCapacity} boş yer, yüzde ${stat.occupancyPercent} dolu`;
}

/**
 * İstanbul ilçe haritası.
 * props:
 *  - stats:     { [ilçeAdı]: { lotCount, emptyCapacity, capacity, occupancyPercent } }
 *  - selected:  seçili ilçenin adı (veya null)
 *  - matches:   aramayla eşleşen ilçe adları (Set)
 *  - onSelect:  ilçeye tıklanınca çağrılır
 */
export default function DistrictMap({ stats, selected, matches, onSelect }) {
  const [hovered, setHovered] = useState(null);
  const hoveredStat = hovered ? stats[hovered] : null;

  const handleKey = (e, name) => {
    if (e.key === 'Enter' || e.key === ' ') {
      e.preventDefault();
      onSelect(name);
    }
  };

  return (
    <div className="district-map">
      <svg
        viewBox={`0 0 ${geo.w} ${geo.h}`}
        className="district-map__svg"
        role="group"
        aria-label="İstanbul ilçe haritası. Bir ilçe seçmek için tıklayın."
      >
        {geo.districts.map((d) => {
          const className = [
            'district',
            selected === d.name && 'is-selected',
            matches.has(d.name) && 'is-match',
            !stats[d.name] && 'is-empty',
          ].filter(Boolean).join(' ');

          return (
            <path
              key={d.name}
              d={d.d}
              className={className}
              tabIndex={0}
              role="button"
              aria-pressed={selected === d.name}
              aria-label={describe(d.name, stats[d.name])}
              onClick={() => onSelect(d.name)}
              onKeyDown={(e) => handleKey(e, d.name)}
              onMouseEnter={() => setHovered(d.name)}
              onMouseLeave={() => setHovered(null)}
              onFocus={() => setHovered(d.name)}
              onBlur={() => setHovered(null)}
            />
          );
        })}

        {geo.districts
          .filter((d) => d.area >= LABEL_MIN_AREA || d.name === selected || matches.has(d.name))
          .map((d) => (
            <text
              key={`label-${d.name}`}
              x={d.lx}
              y={d.ly}
              className={'district-label' + (d.name === selected ? ' is-selected' : '')}
              aria-hidden="true"
            >
              {d.name}
            </text>
          ))}
      </svg>

      {hovered && (
        <div className="district-map__tooltip" aria-hidden="true">
          <strong>{hovered}</strong>
          {hoveredStat ? (
            <span>
              {hoveredStat.lotCount} otopark · {hoveredStat.emptyCapacity.toLocaleString('tr-TR')} boş yer · %
              {hoveredStat.occupancyPercent} dolu
            </span>
          ) : (
            <span>Bu ilçede İSPARK otoparkı yok</span>
          )}
        </div>
      )}

    </div>
  );
}
