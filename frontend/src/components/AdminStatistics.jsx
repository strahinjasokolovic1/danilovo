import React, { useState, useEffect } from 'react';
import {
  BarChart, Bar, PieChart, Pie, Cell, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, LineChart, Line
} from 'recharts';
import { getStatistika } from '../api/statistikaApi';
import Card from './ui/Card';
import '../styles/AdminStatistics.css';

/**
 * Admin panel komponenta za prikaz statistike i grafikona.
 * Prikazuje: broj prijava po statusu, vrsti ispita, terminu, i ukupnu uplatu.
 */
const AdminStatistics = () => {
  const [statistika, setStatistika] = useState(null);
  const [greška, setGreška] = useState(null);
  const [učitavanje, setUčitavanje] = useState(true);

  useEffect(() => {
    const učitajStatistiku = async () => {
      try {
        setUčitavanje(true);
        const odgovor = await getStatistika();
        setStatistika(odgovor.data);
        setGreška(null);
      } catch (err) {
        setGreška('Nije moguće učitati statistiku');
        console.error(err);
      } finally {
        setUčitavanje(false);
      }
    };
    učitajStatistiku();
  }, []);

  const BOJE = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4'];

  // Mapiranje svih statusa prijave na čitljive nazive
  const NAZIVI_STATUSA = {
    U_KREIRANJU: 'U kreiranju',
    NA_CEKANJU: 'Na čekanju',
    NA_PROVERI: 'Na proveri',
    PRIJAVLJEN: 'Prijavljen',
    ODBIJENA: 'Odbijena',
    OTKAZANA: 'Otkazana'
  };

  if (učitavanje) {
    return <div className="flex justify-center p-8"><p>Učitavanje statistike...</p></div>;
  }

  if (greška || !statistika) {
    return <div className="flex justify-center p-8 text-red-600"><p>{greška || 'Nije moguće učitati podatke'}</p></div>;
  }

  // Pripremi podatke za grafikon statusa
  const podaciStatus = Object.entries(statistika.prijavePoStatusu || {}).map(([status, broj]) => ({
    name: NAZIVI_STATUSA[status] || status,
    value: broj
  }));

  // Pripremi podatke za grafikon vrsti ispita
  const podaciVrste = Object.entries(statistika.prijavePoVrstiIspita || {}).map(([vrsta, broj]) => ({
    name: vrsta || 'Nepoznato',
    value: broj
  }));

  // Pripremi podatke za grafikon po terminima
  const podaciTermini = Object.entries(statistika.prijavePoTerminu || {}).map(([terminId, broj]) => ({
    name: `Termin ${terminId}`,
    value: broj
  }));

  return (
    <div className="admin-statistics">
      <h2 className="text-3xl font-bold mb-8">Admin Dashboard - Statistika</h2>

      {/* Brojne kartice */}
      <div className="grid grid-cols-2 gap-4 md:grid-cols-4 mb-8">
        <Card className="text-center">
          <div className="text-2xl font-bold text-blue-600">{statistika.ukupnoPrijava}</div>
          <div className="text-gray-600 mt-2">Ukupno prijava</div>
        </Card>
        <Card className="text-center">
          <div className="text-2xl font-bold text-green-600">{statistika.prijavjenih}</div>
          <div className="text-gray-600 mt-2">Prijavljena</div>
        </Card>
        <Card className="text-center">
          <div className="text-2xl font-bold text-yellow-600">{statistika.naCekanju}</div>
          <div className="text-gray-600 mt-2">Na čekanju</div>
        </Card>
        <Card className="text-center">
          <div className="text-2xl font-bold text-red-600">{statistika.ukupnoUplata?.toLocaleString('sr-RS')} RSD</div>
          <div className="text-gray-600 mt-2">Ukupno uplata</div>
        </Card>
      </div>

      {/* Grafikoni */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8 mb-8">
        
        {/* Pie Chart - Status */}
        {podaciStatus.length > 0 && (
          <Card>
            <h3 className="text-xl font-bold mb-4">Prijave po statusu</h3>
            <ResponsiveContainer width="100%" height={300}>
              <PieChart>
                <Pie
                  data={podaciStatus}
                  dataKey="value"
                  nameKey="name"
                  cx="50%"
                  cy="50%"
                  outerRadius={100}
                  label
                >
                  {podaciStatus.map((item, index) => (
                    <Cell key={`cell-${index}`} fill={BOJE[index % BOJE.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </Card>
        )}

        {/* Bar Chart - Vrsta ispita */}
        {podaciVrste.length > 0 && (
          <Card>
            <h3 className="text-xl font-bold mb-4">Prijave po vrsti ispita</h3>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={podaciVrste}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="value" fill="#3b82f6" />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        )}

        {/* Bar Chart - Termini */}
        {podaciTermini.length > 0 && (
          <Card>
            <h3 className="text-xl font-bold mb-4">Prijave po terminu</h3>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={podaciTermini}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="value" fill="#10b981" />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        )}
      </div>

    </div>
  );
};

export default AdminStatistics;
