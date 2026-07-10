import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { kreirajDraft } from '../api/prijavaApi';
import { izvuciPoruku } from '../utils/format';
import Poruka from '../components/Poruka';

// "Nova prijava" odmah pravi prazan draft (status U_KREIRANJU) i vodi kandidata
// na editor te prijave. Stavke (termini) se biraju naknadno i ne moraju odmah —
// draft ostaje sacuvan u "Moje prijave" dok se ne finalizuje ili obrise.
export default function NovaPrijava() {
  const [greska, setGreska] = useState('');
  const navigate = useNavigate();
  // StrictMode u devu montira efekat dvaput; ref sprecava kreiranje dva drafta
  const zapoceto = useRef(false);

  useEffect(() => {
    if (zapoceto.current) {
      return;
    }
    zapoceto.current = true;
    kreirajDraft()
      .then((prijava) => navigate(`/prijava/${prijava.idPrijava}`, { replace: true }))
      .catch((err) => setGreska(izvuciPoruku(err, 'Kreiranje prijave nije uspelo.')));
  }, [navigate]);

  return (
    <div className="w-full max-w-container-max mx-auto px-gutter py-lg flex flex-col gap-md">
      {greska ? (
        <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>
      ) : (
        <p className="font-body-md text-body-md text-on-surface-variant">Kreiranje prijave…</p>
      )}
    </div>
  );
}
