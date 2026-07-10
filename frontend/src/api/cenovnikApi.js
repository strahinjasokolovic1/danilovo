import api from './axios';

// GET /api/cenovnik - [{idCenovnik, datumOd, datumDo, stavke:[{tipIspitaId, naziv, cena}]}]
export async function getCenovnik() {
  const response = await api.get('/cenovnik');
  return response.data;
}

// admin: PUT /api/cenovnik/{id} - body: {datumOd, datumDo, stavke:[{tipIspitaId, cena}]}
export async function izmeniCenovnik(id, cenovnik) {
  const response = await api.put(`/cenovnik/${id}`, cenovnik);
  return response.data;
}
