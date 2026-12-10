import { inject } from "@angular/core";
import { HttpInterceptorFn } from "@angular/common/http";
import { SessionService } from "./session.service";

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const header = inject(SessionService).header();
  if (request.url.startsWith("/api/") && header) {
    request = request.clone({ setHeaders: { Authorization: header } });
  }
  return next(request);
};
