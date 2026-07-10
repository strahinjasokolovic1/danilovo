import api from './axios';

// kandidat: POST /api/prijave - body: {terminIdList}; cenu racuna server
// (jednokoracno kreiranje + finalizacija; UI koristi draft tok ispod)
export async function dodajPrijavu(terminIdList) {
  const response = await api.post('/prijave', { terminIdList });
  return response.data;
}

// --- draft tok: prazan draft -> dodavanje/uklanjanje stavki -> finalizacija ---

// kandidat: POST /api/prijave/draft - pravi prazan draft (status U_KREIRANJU)
export async function kreirajDraft() {
  const response = await api.post('/prijave/draft');
  return response.data;
}

// kandidat/vlasnik: GET /api/prijave/{id} - jedna prijava (za nastavak drafta)
export async function getPrijava(id) {
  const response = await api.get(`/prijave/${id}`);
  return response.data;
}

// kandidat: POST /api/prijave/{id}/stavke - dodaje termin u draft -> vraca azuriranu prijavu
export async function dodajStavku(id, terminId) {
  const response = await api.post(`/prijave/${id}/stavke`, { terminId });
  return response.data;
}

// kandidat: DELETE /api/prijave/{id}/stavke/{rbr} - uklanja stavku iz drafta -> vraca azuriranu prijavu
export async function ukloniStavku(id, redniBroj) {
  const response = await api.delete(`/prijave/${id}/stavke/${redniBroj}`);
  return response.data;
}

// kandidat: POST /api/prijave/{id}/finalizuj - draft (U_KREIRANJU -> NA_CEKANJU) + uplatnica
export async function finalizujPrijavu(id) {
  const response = await api.post(`/prijave/${id}/finalizuj`);
  return response.data;
}

// kandidat: GET /api/prijave/moje (kandidat se cita iz JWT-a)
export async function getMojePrijave() {
  const response = await api.get('/prijave/moje');
  return response.data;
}

// kandidat: uklanjanje sopstvene prijave — draft (U_KREIRANJU) se brise trajno,
// a prijava koja ceka uplatu (NA_CEKANJU) prelazi u OTKAZANA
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
