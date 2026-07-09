import api from './axios';

export async function getTipoviIspita() {
  const response = await api.get('/tipovi-ispita');
  return response.data;
}

export async function dodajTipIspita(tipIspita) {
  const response = await api.post('/tipovi-ispita', tipIspita);
  return response.data;
}

export async function izmeniTipIspita(id, tipIspita) {
  const response = await api.put(`/tipovi-ispita/${id}`, tipIspita);
  return response.data;
}

export async function obrisiTipIspita(id) {
  await api.delete(`/tipovi-ispita/${id}`);
}
