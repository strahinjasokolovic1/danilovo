import api from './axios';

// GET /api/termini (+ opcioni filter po vrsti ispita)
export async function getTermini(vrstaIspita) {
  const params = vrstaIspita ? { vrstaIspita } : {};
  const response = await api.get('/termini', { params });
  return response.data;
}

export async function getTermin(id) {
  const response = await api.get(`/termini/${id}`);
  return response.data;
}

// admin: POST /api/termini - body: {datum, vremePocetka, vrstaIspita, adresa}
export async function dodajTermin(termin) {
  const response = await api.post('/termini', termin);
  return response.data;
}

export async function izmeniTermin(id, termin) {
  const response = await api.put(`/termini/${id}`, termin);
  return response.data;
}

export async function obrisiTermin(id) {
  await api.delete(`/termini/${id}`);
}

// admin: spisak kandidata sa evidentiranom uplatom (PRIJAVLJEN) za termin
export async function getKandidatiZaTermin(id) {
  const response = await api.get(`/termini/${id}/kandidati`);
  return response.data;
}

export async function exportKandidatiPdf(id) {
  const response = await api.get(`/termini/${id}/kandidati/export/pdf`, { responseType: 'blob' });

  const contentDisposition = response.headers['content-disposition'] || '';
  const match = contentDisposition.match(/filename\*?=(?:UTF-8'')?"?([^";]+)"?/i);
  const fileName = match ? decodeURIComponent(match[1]) : `spisak-kandidata-${id}.pdf`;

  const blob = new Blob([response.data], { type: 'application/pdf' });
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
