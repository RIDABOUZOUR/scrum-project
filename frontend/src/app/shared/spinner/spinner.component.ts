import { Component, input } from '@angular/core';

@Component({
  selector: 'app-spinner',
  standalone: true,
  template: `<span class="spinner" [style.width]="size() + 'rem'" [style.height]="size() + 'rem'"></span>`,
})
export class SpinnerComponent {
  size = input<number>(1);
}
