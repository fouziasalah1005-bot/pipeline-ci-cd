import { HttpErrorResponse } from '@angular/common/http';

/**
 * Traduit une erreur HTTP en message lisible.
 * Les backends Spring renvoient leurs erreurs au format "Problem Details" :
 *   { "status": 409, "title": "Stock insuffisant", "detail": "Stock insuffisant pour « Écran » ..." }
 * On affiche "detail" quand il existe, sinon le message de repli.
 */
export function apiErrorMessage(err: unknown, fallback: string): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return `${fallback} (service injoignable)`; // backend éteint ou CORS refusé
    }
    const detail = (err.error as { detail?: string } | null)?.detail;
    if (detail) {
      return detail;
    }
  }
  return fallback;
}
