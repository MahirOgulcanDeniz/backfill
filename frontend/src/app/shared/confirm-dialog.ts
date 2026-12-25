import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule } from '@angular/material/dialog';
import { Observable, filter } from 'rxjs';

interface ConfirmData {
  title: string;
  text: string;
  action: string;
}

@Component({
  selector: 'app-confirm-dialog',
  imports: [MatButtonModule, MatDialogModule],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <mat-dialog-content>{{ data.text }}</mat-dialog-content>
    <mat-dialog-actions align="end">
      <button matButton mat-dialog-close>Vazgeç</button>
      <button matButton="filled" [mat-dialog-close]="true">{{ data.action }}</button>
    </mat-dialog-actions>
  `,
})
class ConfirmDialog {
  protected readonly data = inject<ConfirmData>(MAT_DIALOG_DATA);
}

/** Emits once if the person confirms, and completes silently otherwise. */
export function confirm(dialog: MatDialog, data: ConfirmData): Observable<true> {
  return dialog
    .open<ConfirmDialog, ConfirmData, true>(ConfirmDialog, { data, maxWidth: '26rem' })
    .afterClosed()
    .pipe(filter((confirmed) => confirmed === true));
}
