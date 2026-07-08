import api from './axios';

// kandidat: POST /api/prijave - body: {terminIdList}; cenu racuna server
export async function dodajPrijavu(terminIdList) {
  const response = await api.post('/prijave', { terminIdList });
  return response.data;
}

// kandidat: GET /api/prijave/moje (kandidat se cita iz JWT-a)
export async function getMojePrijave() {
  const response = await api.get('/prijave/moje');
  return response.data;
}

// kandidat: otkazivanje sopstvene prijave u statusu NA_CEKANJU
export async function otkaziPrijavu(id) {
  await api.delete(`/prijave/${id}`);
}

// admin: pretraga sa opcionim filterima i paginacijom
// filteri: {status, vrstaIspita, terminId, ime, prezime, strana, velicinaStrane}
export async function pretraziPrijave(filteri) {
  const params = Object.fromEntries(
    Object.entries(filteri).filter(([, vrednost]) => vrednost !== '' && vrednost !== null && vrednost !== undefined),
  );
  const response = await api.get('/prijave', { params });
  return response.data;
}

// admin: PUT /api/prijave/{id}/uplata -> status PRIJAVLJEN
export async function evidentirajUplatu(id) {
  const response = await api.put(`/prijave/${id}/uplata`);
  return response.data;
}
