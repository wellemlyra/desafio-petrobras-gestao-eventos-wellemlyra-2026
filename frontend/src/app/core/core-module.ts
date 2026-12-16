import { NgModule, Optional, SkipSelf } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { apiErrorInterceptor } from './api-error.interceptor';
import { loadingInterceptor } from './loading.interceptor';
import { portuguesePaginator } from './portuguese-paginator';

@NgModule({
  providers: [
    provideHttpClient(withInterceptors([loadingInterceptor, apiErrorInterceptor])),
    { provide: MatPaginatorIntl, useFactory: portuguesePaginator },
  ],
})
export class CoreModule {
  constructor(@Optional() @SkipSelf() parent: CoreModule | null) {
    if (parent) {
      throw new Error('CoreModule deve ser importado só no AppModule.');
    }
  }
}
