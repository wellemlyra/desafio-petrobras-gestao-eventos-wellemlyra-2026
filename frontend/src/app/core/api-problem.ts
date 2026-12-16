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
        title: 'Não foi possível concluir',
        detail: userFacingDetail(error.status),
        status: error.status,
        errors: body.errors,
      };
    }
    return {
      title: 'Não foi possível concluir',
      detail: userFacingDetail(error.status),
      status: error.status,
    };
  }
  return {
    title: 'Não foi possível concluir',
    detail: 'Tente novamente.',
    status: 0,
  };
}

function userFacingDetail(status: number): string {
  if (status === 0) {
    return 'Não foi possível conectar ao serviço. Verifique sua conexão e tente novamente.';
  }
  if (status === 400) {
    return 'Confira os dados informados e corrija os campos destacados.';
  }
  if (status === 404) {
    return 'Este evento não está mais disponível. Ele pode ter sido removido da agenda.';
  }
  if (status === 409) {
    return 'Este evento foi atualizado em outro lugar. Recarregue os dados e tente novamente.';
  }
  if (status >= 500) {
    return 'Não foi possível concluir agora. Tente novamente em alguns instantes.';
  }
  return 'Não foi possível concluir esta ação. Tente novamente.';
}
