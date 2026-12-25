import { HttpErrorResponse } from '@angular/common/http';

const messages: Record<string, string> = {
  VALIDATION_FAILED: 'Bazı alanlar geçersiz. Kontrol edip yeniden dene.',
  UNAUTHENTICATED: 'Oturumun sona erdi. Yeniden giriş yap.',
  INVALID_CREDENTIALS: 'E-posta veya şifre yanlış.',
  FORBIDDEN: 'Bu işlem için yetkin yok.',
  NOT_FOUND: 'Kayıt bulunamadı.',
  REGISTRATION_DISABLED: 'Demoda kayıt kapalı. Hazır hesaplardan biriyle gir.',
  EMAIL_TAKEN: 'Bu e-posta zaten kayıtlı. Giriş yapmayı dene.',
  SLOT_TAKEN: 'Bu saat az önce alındı.',
  PATIENT_OVERLAP: 'Bu saatte başka bir randevun veya bekleyen teklifin var.',
  SLOT_IN_PAST: 'Bu saat geçti. Daha ileri bir saat seç.',
  SLOT_NOT_BOOKABLE: 'Hekim bu saatte çalışmıyor. Başka bir saat seç.',
  TREATMENT_NOT_OFFERED: 'Hekim bu hizmeti artık vermiyor.',
  APPOINTMENT_NOT_CANCELLABLE: 'Bu randevu artık iptal edilemez.',
  APPOINTMENT_NOT_MARKABLE: 'Yalnızca saati geçmiş randevular işaretlenebilir.',
  TIME_OFF_CONFLICT: 'Bu tarihlerde aktif randevu var. Önce randevuları iptal et.',
};

export function errorCode(error: unknown): string | undefined {
  return error instanceof HttpErrorResponse ? error.error?.code : undefined;
}

export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse && error.status === 0) {
    return 'Sunucuya ulaşılamadı. Bağlantını kontrol edip yeniden dene.';
  }
  return messages[errorCode(error) ?? ''] ?? 'İşlem tamamlanamadı. Biraz sonra yeniden dene.';
}
