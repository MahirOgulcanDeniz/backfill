import { httpResource } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { errorMessage } from '../core/errors';
import { Session } from '../core/models';
import { DemoAccount, SessionService } from '../core/session.service';

@Component({
  selector: 'app-login',
  imports: [MatButtonModule, MatFormFieldModule, MatInputModule, ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class LoginPage {
  private readonly session = inject(SessionService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly config = httpResource<{ demoMode: boolean }>(() => '/api/config');
  protected readonly registering = signal(false);
  protected readonly busy = signal(false);
  protected readonly error = signal('');

  protected readonly accounts: { id: DemoAccount; name: string; hint: string }[] = [
    { id: 'AYSE', name: 'Hasta Ayşe', hint: 'Yaklaşan randevuları var, birini iptal edebilir.' },
    { id: 'CAN', name: 'Hasta Can', hint: 'Boş saatlere bakıp randevu alabilir.' },
    { id: 'ADMIN', name: 'Admin', hint: 'Hekimleri, saatleri ve tüm randevuları yönetir.' },
  ];

  protected readonly form = this.fb.group({
    fullName: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  constructor() {
    this.form.controls.fullName.disable();
  }

  protected toggleMode(): void {
    this.registering.update((value) => !value);
    this.error.set('');
    const name = this.form.controls.fullName;
    if (this.registering()) {
      name.enable();
    } else {
      name.disable();
    }
  }

  protected submit(): void {
    if (this.form.invalid || this.busy()) {
      this.form.markAllAsTouched();
      return;
    }
    const { fullName, email, password } = this.form.getRawValue();
    this.open(
      this.registering()
        ? this.session.register(fullName, email, password)
        : this.session.login(email, password),
    );
  }

  protected enterDemo(account: DemoAccount): void {
    this.open(this.session.enterDemo(account));
  }

  private open(request: Observable<Session>): void {
    this.busy.set(true);
    this.error.set('');
    request.subscribe({
      next: () => this.router.navigateByUrl(this.session.home()),
      error: (error: unknown) => {
        this.busy.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
