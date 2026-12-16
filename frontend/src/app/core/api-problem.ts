import { HttpErrorResponse } from '@angular/common/http';
import { ApiProblem } from './models/event.model';

export class ApiProblemError extends Error {
  constructor(readonly problem: ApiProblem) {
    super(problem.detail);
  }
}

export function toApiProblem(error: unknown): ApiProblem {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiProblem> | null;
    if (body && typeof body === 'object') {
      return {
        title: body.title ?? 'Não foi possível concluir',
        detail: body.detail ?? 'Tente novamente.',
        status: error.status,
        errors: body.errors,
      };
    }
    return {
      title: 'Não foi possível concluir',
      detail: error.status === 0
        ? 'Não foi possível falar com o servidor.'
        : 'Tente novamente.',
      status: error.status,
    };
  }
  return {
    title: 'Não foi possível concluir',
    detail: 'Tente novamente.',
    status: 0,
  };
}
