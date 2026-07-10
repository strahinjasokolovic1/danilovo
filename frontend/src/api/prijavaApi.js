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

// kandidat: prilaganje dokaza o uplati (multipart: fajl + naziv banke) -> NA_PROVERI
export async function priloziUplatu(id, fajl, nazivBanke) {
  const forma = new FormData();
  forma.append('dokaz', fajl);
  forma.append('nazivBanke', nazivBanke);
  const response = await api.post(`/prijave/${id}/uplata`, forma);
  return response.data;
}

// admin ili vlasnik: preuzimanje prilozenog dokaza kao Blob (JWT ide kroz interceptor)
export async function preuzmiDokaz(id) {
  const response = await api.get(`/prijave/${id}/uplata/dokaz`, { responseType: 'blob' });
  return response.data;
}

// admin: pretraga sa opcionim filterima i paginacijom
// filteri: {status, tipIspitaId, terminId, ime, prezime, strana, velicinaStrane}
export async function pretraziPrijave(filteri) {
  const params = Object.fromEntries(
    Object.entries(filteri).filter(([, vrednost]) => vrednost !== '' && vrednost !== null && vrednost !== undefined),
  );
  const response = await api.get('/prijave', { params });
  return response.data;
}

// admin: PUT /api/prijave/{id}/odobri -> status PRIJAVLJEN
export async function odobriPrijavu(id) {
  const response = await api.put(`/prijave/${id}/odobri`);
  return response.data;
}

// admin: PUT /api/prijave/{id}/odbij -> status ODBIJENA
export async function odbijPrijavu(id) {
  const response = await api.put(`/prijave/${id}/odbij`);
  return response.data;
}
