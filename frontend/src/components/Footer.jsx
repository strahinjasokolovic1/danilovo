// podnožje sa kontakt informacijama fakulteta
export default function Footer() {
  return (
    <footer className="bg-surface-container-highest border-t border-outline-variant w-full mt-auto">
      <div className="flex flex-col md:flex-row justify-between items-center py-lg px-gutter max-w-container-max mx-auto gap-md">
        <div className="font-headline-md text-headline-md text-primary font-bold">FON</div>
        <div className="font-caption text-caption text-primary order-last md:order-none">
          © 2026 Fakultet organizacionih nauka
        </div>
       
      </div>
    </footer>
  );
}
