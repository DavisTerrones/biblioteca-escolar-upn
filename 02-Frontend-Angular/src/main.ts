import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { AppComponent } from './app/app.component';

bootstrapApplication(AppComponent, {providers: [provideHttpClient()]})
  .catch(err => console.error('No se pudo iniciar Angular:', err));
