/**
 * Türkçe karakterleri sadeleştirip küçük harfe çevirir.
 * Böylece arama kutusuna "kadikoy" yazan da "Kadıköy"ü bulur.
 */
export function normalizeTr(value) {
  return (value ?? '')
    .toLocaleLowerCase('tr')
    .replace(/ı/g, 'i')
    .replace(/ğ/g, 'g')
    .replace(/ü/g, 'u')
    .replace(/ş/g, 's')
    .replace(/ö/g, 'o')
    .replace(/ç/g, 'c');
}
