import { HttpErrorResponse } from '@angular/common/http';
import { apiErrorMessage } from './api-error';

describe('apiErrorMessage', () => {
  it('renvoie le champ "detail" du ProblemDetail renvoyé par le backend', () => {
    const err = new HttpErrorResponse({ status: 409, error: { detail: 'Stock insuffisant' } });
    expect(apiErrorMessage(err, 'Échec')).toBe('Stock insuffisant');
  });

  it('signale un service injoignable quand aucune réponse HTTP n’arrive (status 0)', () => {
    const err = new HttpErrorResponse({ status: 0 });
    expect(apiErrorMessage(err, 'Échec')).toBe('Échec (service injoignable)');
  });

  it('utilise le message de repli si la réponse ne contient pas de "detail"', () => {
    const err = new HttpErrorResponse({ status: 500, error: null });
    expect(apiErrorMessage(err, 'Échec')).toBe('Échec');
  });

  it('utilise le message de repli pour une erreur qui ne vient pas de HTTP', () => {
    expect(apiErrorMessage(new Error('boom'), 'Échec')).toBe('Échec');
  });
});
