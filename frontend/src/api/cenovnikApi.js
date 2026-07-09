import api from './axios';

// GET /api/cenovnik - [{idCenovnik, tipIspitaId, vrstaIspita, cena}]
export async function getCenovnik() {
  const response = await api.get('/cenovnik');
  return response.data;
}

// admin: PUT /api/cenovnik/{id}
export async function izmeniCenu(id, stavka) {
  const response = await api.put(`/cenovnik/${id}`, stavka);
  return response.data;
}
