import axios from 'axios';

// Backend ile konuşan tek yer. Sayfalar axios'u değil, buradaki fonksiyonları kullanır.
const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

export const getDistricts = () =>
  api.get('/districts').then((res) => res.data);

export const getParkingLots = (params) =>
  api.get('/parking-lots', { params }).then((res) => res.data);

export const getParkingLot = (id) =>
  api.get(`/parking-lots/${id}`).then((res) => res.data);

export const getOccupancy = (id, hours = 12) =>
  api.get(`/parking-lots/${id}/occupancy`, { params: { hours } }).then((res) => res.data);

export default api;
