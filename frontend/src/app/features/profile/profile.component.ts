import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

export interface UserProfile {
  id: number;
  username: string;
  fullName: string;
  email: string;
  phone?: string;
  roleName: string;
  shopName?: string;
}

@Component({
  selector: 'app-profile',
  standalone: false,
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {
  profile: UserProfile | null = null;
  profileForm: FormGroup;
  passwordForm: FormGroup;

  savingProfile = false;
  savingPassword = false;
  successMsg = '';
  errorMsg = '';

  constructor(
    private fb: FormBuilder,
    private api: ApiService,
    private auth: AuthService
  ) {
    this.profileForm = this.fb.group({
      fullName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: [''],
      roleName: [{ value: '', disabled: true }] // Strictly read-only
    });

    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.api.call<UserProfile>('PROFILE_GET').subscribe({
      next: (res) => {
        if (res?.data) {
          this.profile = res.data;
          this.profileForm.patchValue({
            fullName: res.data.fullName,
            email: res.data.email,
            phone: res.data.phone || '',
            roleName: res.data.roleName
          });
        }
      },
      error: () => {
        // Fallback to current session info if backend endpoint isn't live yet
        const s = this.auth.session;
        if (s) {
          this.profileForm.patchValue({
            fullName: s.fullName || '',
            email: '',
            phone: '',
            roleName: s.roleName || ''
          });
        }
      }
    });
  }

  saveProfile(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }
    this.savingProfile = true;
    this.successMsg = '';
    this.errorMsg = '';

    // roleName is disabled, so getRawValue() isn't used — never sent to backend
    const payload = {
      fullName: this.profileForm.value.fullName?.trim(),
      email: this.profileForm.value.email?.trim(),
      phone: this.profileForm.value.phone?.trim() || null
    };

    this.api.call<UserProfile>('PROFILE_UPDATE', { body: payload }).subscribe({
      next: (res) => {
        this.savingProfile = false;
        this.successMsg = 'Profile updated successfully.';
        if (this.auth.session && res?.data?.fullName) {
          this.auth.session.fullName = res.data.fullName;
        }
      },
      error: (err) => {
        this.savingProfile = false;
        this.errorMsg = err?.error?.message || 'Failed to update profile.';
      }
    });
  }

  changePassword(): void {
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    const { currentPassword, newPassword, confirmPassword } = this.passwordForm.value;
    if (newPassword !== confirmPassword) {
      this.errorMsg = 'New password and confirm password do not match.';
      return;
    }

    this.savingPassword = true;
    this.successMsg = '';
    this.errorMsg = '';

    this.api.call<void>('PROFILE_CHANGE_PASSWORD', {
      body: { currentPassword, newPassword }
    }).subscribe({
      next: () => {
        this.savingPassword = false;
        this.successMsg = 'Password updated successfully.';
        this.passwordForm.reset();
      },
      error: (err) => {
        this.savingPassword = false;
        this.errorMsg = err?.error?.message || 'Failed to change password.';
      }
    });
  }
}