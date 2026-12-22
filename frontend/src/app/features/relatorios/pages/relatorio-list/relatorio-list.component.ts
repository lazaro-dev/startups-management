import { Component, OnInit, inject, signal } from '@angular/core';
import { finalize } from 'rxjs';

import { AlertComponent } from '@/app/shared/components/alert/alert.component';
import { ButtonComponent } from '@/app/shared/components/button/button.component';
import { getApiErrorMessage } from '@/app/shared/crud/api-error';
import { Relatorio } from '../../models/relatorio.model';
import { RelatorioService } from '../../services/relatorio.service';

/** Relatórios em PDF, cada um gerado por uma consulta SQL exibida na própria tela. */
@Component({
  selector: 'app-relatorio-list',
  standalone: true,
  imports: [AlertComponent, ButtonComponent],
  templateUrl: './relatorio-list.component.html',
})
export class RelatorioListComponent implements OnInit {
  private readonly service = inject(RelatorioService);

  readonly relatorios = signal<Relatorio[]>([]);
  readonly generating = signal<string | null>(null);
  readonly errorMessage = signal('');

  ngOnInit(): void {
    this.service.findAll().subscribe({
      next: (relatorios) => this.relatorios.set(relatorios),
      error: (error) =>
        this.errorMessage.set(
          getApiErrorMessage(error, 'Não foi possível carregar os relatórios.'),
        ),
    });
  }

  /**
   * A aba é aberta já no clique (antes da resposta), senão o navegador a trataria como pop-up e a
   * bloquearia. Se não abrir, o PDF é baixado.
   */
  open(relatorio: Relatorio): void {
    const tab = window.open('', '_blank');
    this.generating.set(relatorio.id);
    this.errorMessage.set('');

    this.service
      .pdf(relatorio.id)
      .pipe(finalize(() => this.generating.set(null)))
      .subscribe({
        next: (pdf) => {
          const url = URL.createObjectURL(pdf);

          if (tab) {
            tab.location.href = url;
          } else {
            const link = document.createElement('a');
            link.href = url;
            link.download = `${relatorio.id}.pdf`;
            link.click();
          }

          setTimeout(() => URL.revokeObjectURL(url), 60_000);
        },
        error: (error) => {
          tab?.close();
          this.errorMessage.set(getApiErrorMessage(error, 'Não foi possível gerar o relatório.'));
        },
      });
  }
}
