import { HttpErrorResponse } from '@angular/common/http';
import { toApiProblem } from './api-problem';

describe('toApiProblem', () => {
  it('hides technical details from a missing-event response', () => {
    const problem = toApiProblem(new HttpErrorResponse({
      status: 404,
      error: { title: 'Evento não encontrado', detail: 'Evento 42 não encontrado.' },
    }));

    expect(problem.detail).toBe('Este evento não está mais disponível. Ele pode ter sido removido da agenda.');
    expect(problem.detail).not.toContain('42');
  });

  it('uses a friendly message for server errors', () => {
    const problem = toApiProblem(new HttpErrorResponse({
      status: 500,
      error: { detail: 'SQL exception at database.events' },
    }));

    expect(problem.detail).toBe('Não foi possível concluir agora. Tente novamente em alguns instantes.');
    expect(problem.detail).not.toContain('SQL');
  });

  it('preserves field validation messages while keeping the summary friendly', () => {
    const problem = toApiProblem(new HttpErrorResponse({
      status: 400,
      error: {
        detail: 'Request body invalid',
        errors: [{ field: 'title', message: 'Informe o título.' }],
      },
    }));

    expect(problem.detail).toBe('Confira os dados informados e corrija os campos destacados.');
    expect(problem.errors).toEqual([{ field: 'title', message: 'Informe o título.' }]);
  });
});
