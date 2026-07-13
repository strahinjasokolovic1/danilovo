import api from './axios';

// GET /api/cenovnik - [{idCenovnik, datumOd, datumDo, stavke:[{tipIspitaId, naziv, cena}]}]
export async function getCenovnik() {
  const response = await api.get('/cenovnik');
  return response.data;
}

// admin: POST /api/cenovnik - kreira novu verziju cenovnika
// body: {datumOd, datumDo, stavke:[{tipIspitaId, cena}]}
export async function kreirajCenovnik(cenovnik) {
  const response = await api.post('/cenovnik', cenovnik);
  return response.data;
}

// admin: PUT /api/cenovnik/{id} - body: {datumOd, datumDo, stavke:[{tipIspitaId, cena}]}
export async function izmeniCenovnik(id, cenovnik) {
  const response = await api.put(`/cenovnik/${id}`, cenovnik);
  return response.data;
}

// admin: DELETE /api/cenovnik/{id} - briše cenovnik koji trenutno ne važi
export async function obrisiCenovnik(id) {
  await api.delete(`/cenovnik/${id}`);
}
