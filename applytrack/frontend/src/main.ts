import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { AppComponent } from './app/app.component';

// On démarre l'appli avec le composant racine.
// provideHttpClient() active HttpClient pour pouvoir appeler l'API Spring Boot.
bootstrapApplication(AppComponent, {
  providers: [provideHttpClient()]
}).catch(err => console.error(err));
