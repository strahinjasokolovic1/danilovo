// Verna reprodukcija zvaničnog obrasca „НАЛОГ ЗА УПЛАТУ" (ćirilica, crno-belo).
// Namenjeno štampi/preuzimanju (Sačuvaj kao PDF iz dijaloga za štampu).

// jedno polje sa okvirom: labela iznad, vrednost u uokvirenom pravougaoniku
function Polje({ label, value, visina = 'normal', className = '' }) {
  const visine = {
    normal: 'min-h-[28px]',
    visoko: 'min-h-[68px]',
  };
  return (
    <div className={`flex flex-col ${className}`}>
      <span className="text-[10px] leading-tight mb-1">{label}</span>
      <div
        className={`border border-black px-2 py-1 text-[14px] font-semibold break-words ${visine[visina]}`}
      >
        {value}
      </div>
    </div>
  );
}

// linija za potpis / datum: vrednost iznad crte, labela ispod crte
function Linija({ label, value }) {
  return (
    <div className="flex flex-col">
      <div className="min-h-[26px] flex items-end justify-center pb-1 text-[13px] font-semibold">
        {value}
      </div>
      <div className="border-t border-black pt-1 text-[10px] leading-tight">{label}</div>
    </div>
  );
}

/**
 * @param {{
 *   uplatilac: string,
 *   svrhaUplate: string,
 *   primalac: string,
 *   sifraPlacanja: string,
 *   valuta: string,
 *   iznos: number,
 *   racunPrimaoca: string,
 *   brojModela: string,
 *   pozivNaBroj: string,
 *   mesto: string,
 *   datum: string,
 * }} props
 */
export default function NalogZaUplatu({
  uplatilac,
  svrhaUplate,
  primalac,
  sifraPlacanja,
  valuta,
  iznos,
  racunPrimaoca,
  brojModela,
  pozivNaBroj,
  mesto,
  datum,
}) {
  const iznosFormatiran = Number(iznos).toLocaleString('sr-RS', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

  return (
    <div className="overflow-x-auto">
      <div className="mx-auto w-full min-w-[640px] max-w-[820px] border border-black bg-white p-6 text-black">
        {/* Gornji deo: leva kolona (uplatilac/svrha/primalac) + desna kolona (nalog) */}
        <div className="grid grid-cols-[1.15fr_1fr] gap-x-8">
          {/* Leva kolona */}
          <div className="flex flex-col gap-4">
            <Polje label="уплатилац" value={uplatilac} visina="visoko" />
            <Polje label="сврха уплате" value={svrhaUplate} />
            <Polje label="прималац" value={primalac} visina="visoko" />
          </div>

          {/* Desna kolona */}
          <div className="flex flex-col gap-4">
            <div className="text-right text-[18px] font-bold tracking-wide">НАЛОГ ЗА УПЛАТУ</div>
            <div className="grid grid-cols-[64px_64px_1fr] gap-2">
              <Polje label="шифра плаћања" value={sifraPlacanja} />
              <Polje label="валута" value={valuta} />
              <Polje label="износ" value={`= ${iznosFormatiran}`} />
            </div>
            <Polje label="рачун примаоца" value={racunPrimaoca} className="tracking-wider" />
            <div className="grid grid-cols-[64px_1fr] gap-2">
              <Polje label="број модела" value={brojModela} />
              <Polje label="позив на број (одобрење)" value={pozivNaBroj} className="tracking-wider" />
            </div>
          </div>
        </div>

        {/* Donji deo: potpis, mesto i datum prijema, datum valute */}
        <div className="mt-10 grid grid-cols-2 gap-x-10">
          <Linija label="печат и потпис уплатиоца" />
          <div />
        </div>
        <div className="mt-10 grid grid-cols-2 gap-x-10">
          <Linija label="место и датум пријема" value={mesto ? `${mesto}, ${datum}` : datum} />
          <Linija label="датум валуте" value={datum} />
        </div>
      </div>
    </div>
  );
}
