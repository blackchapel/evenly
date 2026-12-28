const features = [
  ["Captured for you", "Bank alert emails become expenses, using read-only access that you grant and can remove."],
  ["Split your way", "Households and groups, split equally, by percentage, exact amounts or shares."],
  ["Card bills counted once", "Paying a credit card bill is listed, but never counted as spending a second time."],
  ["See where it goes", "Categories, budgets, bill reminders and graphs."],
] as const;

export function Home() {
  return (
    <>
      <h1>Expenses that record and split themselves.</h1>
      <p className="lead">Evenly is an expense and budget tracker for Android.</p>
      <p className="status">In development. There is nothing to install yet.</p>
      <ul className="features">
        {features.map(([title, text]) => (
          <li key={title}>
            <h2>{title}</h2>
            <p>{text}</p>
          </li>
        ))}
      </ul>
    </>
  );
}
