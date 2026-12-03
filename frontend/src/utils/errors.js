// Backend'in hata cevabından okunur bir mesaj çıkarır
export function errorMessage(err) {
    const data = err.response?.data;
    if (data?.errors) return Object.values(data.errors)[0];   // @Valid alan hataları
    return data?.message || 'Sunucuya ulaşılamadı, tekrar dene.';
}