import axios from 'axios';
import { clearAuth, getToken } from '../utils/auth';

// Backend ile konuşan tek yer. Sayfalar axios'u değil, buradaki fonksiyonları kullanır.
const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

// Her istekten önce çalışır: token varsa Authorization başlığına ekler
api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

//her istekten önce çalışır token varsa authorization başlığına ekler böylece sayfalarda toknela hiç uğraşmıyoruz
// Backend 401 döndürürse (token süresi dolmuş/geçersiz) çıkış yap ve giriş ekranına gönder.
// Giriş isteğinin kendisi 401 dönerse (yanlış şifre) bu kurala girmesin.
api.interceptors.response.use(
    (response) => response,
    (error) => {
      const isAuthRequest = error.config?.url?.startsWith('/auth/');
      if (error.response?.status === 401 && !isAuthRequest && getToken()) {
        clearAuth();
        window.location.href = '/giris';
      }
      return Promise.reject(error);
    },
);

//kimlik doğrulama
export const login = (email, password) =>
    api.post('/auth/login', { email, password }).then((res) => res.data);

export const register = (data) =>
    api.post('/auth/register', data).then((res) => res.data);

//otoparklar

export const getDistricts = () =>
    api.get('/districts').then((res) => res.data);

export const getParkingLots = (params) =>
    api.get('/parking-lots', { params }).then((res) => res.data);

export const getParkingLot = (id) =>
    api.get(`/parking-lots/${id}`).then((res) => res.data);

export const getOccupancy = (id, hours = 12) =>
    api.get(`/parking-lots/${id}/occupancy`, { params: { hours } }).then((res) => res.data);

// --- Araçlar ---
export const getVehicles = () =>
    api.get('/vehicles').then((res) => res.data);

export const createVehicle = (data) =>
    api.post('/vehicles', data).then((res) => res.data);

export const updateVehicle = (id, data) =>
    api.put(`/vehicles/${id}`, data).then((res) => res.data);

export const deleteVehicle = (id) =>
    api.delete(`/vehicles/${id}`);

// --- Rezervasyonlar ---
export const getReservations = () =>
    api.get('/reservations').then((res) => res.data);

export const createReservation = (data) =>
    api.post('/reservations', data).then((res) => res.data);

export const cancelReservation = (id) =>
    api.patch(`/reservations/${id}/cancel`).then((res) => res.data);

// --- Favoriler ---
export const getFavorites = () =>
    api.get('/favorites').then((res) => res.data);

export const getFavoriteIds = () =>
    api.get('/favorites/ids').then((res) => res.data);

export const addFavorite = (parkingLotId) =>
    api.post(`/favorites/${parkingLotId}`);

export const removeFavorite = (parkingLotId) =>
    api.delete(`/favorites/${parkingLotId}`);

// --- Abonelikler ---
export const getPlans = () =>
    api.get('/subscriptions/plans').then((res) => res.data);

export const getSubscriptions = () =>
    api.get('/subscriptions').then((res) => res.data);

export const createSubscription = (data) =>
    api.post('/subscriptions', data).then((res) => res.data);

export const cancelSubscription = (id) =>
    api.patch(`/subscriptions/${id}/cancel`).then((res) => res.data);
export default api;
