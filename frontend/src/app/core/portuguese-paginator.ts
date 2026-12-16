import { MatPaginatorIntl } from '@angular/material/paginator';

export function portuguesePaginator(): MatPaginatorIntl {
  const labels = new MatPaginatorIntl();
  labels.itemsPerPageLabel = 'Itens por página';
  labels.nextPageLabel = 'Próxima página';
  labels.previousPageLabel = 'Página anterior';
  labels.firstPageLabel = 'Primeira página';
  labels.lastPageLabel = 'Última página';
  labels.getRangeLabel = (page, pageSize, length) => {
    if (length === 0 || pageSize === 0) {
      return `0 de ${length}`;
    }
    const start = page * pageSize;
    const end = Math.min(start + pageSize, length);
    return `${start + 1} a ${end} de ${length}`;
  };
  return labels;
}
