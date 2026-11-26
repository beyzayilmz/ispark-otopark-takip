import axios from 'axios';
import { getToken } from '../utils/auth';

// Backend ile konuşan tek yer. Sayfalar axios'u değil, buradaki fonksiyonları kullanır.
const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

//her istekten önce çalışır token varsa authorization başlığına ekler böylece sayfalarda toknela hiç uğraşmıyoruz
api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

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

export default api;
