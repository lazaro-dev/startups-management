import { Component, input, output } from '@angular/core';

/** Janela modal. O conteúdo é projetado; Esc, o "×" e o clique fora emitem `close`. */
@Component({
  selector: 'ui-modal',
  standalone: true,
  templateUrl: './modal.component.html',
})
export class ModalComponent {
  readonly title = input.required<string>();
  readonly size = input<'md' | 'lg'>('md');

  readonly close = output<void>();
}
