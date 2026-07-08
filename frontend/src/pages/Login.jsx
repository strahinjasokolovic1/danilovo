import { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { login } from '../api/authApi';
import { useAuth } from '../context/AuthContext';
import { izvuciPoruku } from '../utils/format';
import Card from '../components/ui/Card';
import Button from '../components/ui/Button';
import { Field, Input } from '../components/ui/Field';
import Poruka from '../components/Poruka';

export default function Login() {
  const [forma, setForma] = useState({ username: '', password: '' });
  const [greska, setGreska] = useState('');
  const [salje, setSalje] = useState(false);
  const auth = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  // poruka o uspesnoj registraciji prosledjena kroz navigate state
  const porukaUspeha = location.state?.poruka;

  const promeni = (event) => {
    setForma({ ...forma, [event.target.name]: event.target.value });
  };

  const posalji = async (event) => {
    event.preventDefault();
    setGreska('');
    setSalje(true);
    try {
      const odgovor = await login(forma);
      auth.login(odgovor);
      navigate(odgovor.uloga === 'ADMINISTRATOR' ? '/admin/prijave' : '/');
    } catch (err) {
      setGreska(izvuciPoruku(err, 'Prijava nije uspela.'));
    } finally {
      setSalje(false);
    }
  };

  return (
    <div className="w-full max-w-container-max mx-auto px-gutter py-xl flex justify-center">
      <div className="w-full max-w-md flex flex-col gap-md">
        <div className="text-center flex flex-col gap-xs">
          <h1 className="font-headline-lg text-headline-lg text-primary">Prijava na sistem</h1>
          <p className="font-body-md text-body-md text-on-surface-variant">
            Unesite svoje pristupne podatke da nastavite.
          </p>
        </div>

        {porukaUspeha && <Poruka tip="success">{porukaUspeha}</Poruka>}
        <Poruka onZatvori={() => setGreska('')}>{greska}</Poruka>

        <Card as="form" onSubmit={posalji} className="p-lg flex flex-col gap-md">
          <Field label="Korisničko ime" htmlFor="username">
            <Input
              id="username"
              name="username"
              value={forma.username}
              onChange={promeni}
              required
              autoFocus
            />
          </Field>
          <Field label="Lozinka" htmlFor="password">
            <Input
              id="password"
              name="password"
              type="password"
              value={forma.password}
              onChange={promeni}
              required
            />
          </Field>
          <Button type="submit" size="lg" className="w-full" disabled={salje}>
            {salje ? 'Prijavljivanje…' : 'Prijavi se'}
          </Button>
        </Card>

        <p className="text-center font-body-md text-body-md text-on-surface-variant">
          Nemate nalog?{' '}
          <Link to="/registracija" className="text-primary font-label-md hover:underline">
            Registrujte se
          </Link>
        </p>
      </div>
    </div>
  );
}
