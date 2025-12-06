/**
 * Notification Service
 * Handles toast notifications and alerts using Material Snackbar
 */
import { Injectable, inject } from '@angular/core';
import { MatSnackBar, MatSnackBarConfig } from '@angular/material/snack-bar';

export type NotificationType = 'success' | 'error' | 'warning' | 'info';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private snackBar = inject(MatSnackBar);

  // Default configuration
  private defaultConfig: MatSnackBarConfig = {
    duration: 4000,
    horizontalPosition: 'right',
    verticalPosition: 'top'
  };

  /** Show success notification */
  success(message: string, action: string = 'OK'): void {
    this.show(message, action, 'success');
  }

  /** Show error notification */
  error(message: string, action: string = 'OK'): void {
    this.show(message, action, 'error');
  }

  /** Show warning notification */
  warning(message: string, action: string = 'OK'): void {
    this.show(message, action, 'warning');
  }

  /** Show info notification */
  info(message: string, action: string = 'OK'): void {
    this.show(message, action, 'info');
  }

  /** Show notification with custom type */
  private show(message: string, action: string, type: NotificationType): void {
    const config: MatSnackBarConfig = {
      ...this.defaultConfig,
      panelClass: [`snackbar-${type}`]
    };
    this.snackBar.open(message, action, config);
  }

  /** Dismiss current notification */
  dismiss(): void {
    this.snackBar.dismiss();
  }
}
