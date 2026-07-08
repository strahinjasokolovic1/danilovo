import api from './axios';

/**
 * API helper za admin statistiku i grafikone.
 * Poziva /api/statistika endpoint za prikupljanje podataka za dashboard.
 */

/**
 * Preuzima sve podatke potrebne za admin dashboard.
 * @returns {Promise} Promise sa StatistikaDTO podacima
 */
export const getStatistika = () => {
  return api.get('/statistika');
};
