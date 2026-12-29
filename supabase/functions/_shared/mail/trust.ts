/**
 * Sender trust: an email counts only if the receiving mail provider verified it.
 *
 * `headers` are the Authentication-Results values in the order they appear. The provider adds its own
 * above anything the sender wrote, so only the first one is believed.
 */
export function dmarcPassed(headers: string[], authServer: string, from: string): boolean {
  const [server, ...results] = (headers[0] ?? "").split(";").map((part) => part.trim());
  if (server.split(/\s+/)[0].toLowerCase() !== authServer.toLowerCase()) return false;
  const domain = from.slice(from.lastIndexOf("@") + 1).toLowerCase();
  return results.some((result) => {
    if (!/^dmarc=pass\b/i.test(result)) return false;
    const checked = /header\.from=([^\s;]+)/i.exec(result)?.[1].toLowerCase();
    return checked !== undefined && (domain === checked || domain.endsWith(`.${checked}`));
  });
}
