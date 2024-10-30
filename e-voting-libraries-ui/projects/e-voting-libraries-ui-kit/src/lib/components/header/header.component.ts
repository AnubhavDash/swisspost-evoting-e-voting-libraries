import {Component, Input, SimpleChanges} from '@angular/core';
import {CommonModule} from '@angular/common';
import {TranslateModule} from '@ngx-translate/core';
import {NgbDropdownModule} from '@ng-bootstrap/ng-bootstrap';
import {LanguageSelectorComponent} from '../language-selector/language-selector.component';
import {LabelPipe} from "../../utilities/labels/label.pipe";
import {LabelService} from "../../utilities/labels/label.service";
import {LabelledHostlessComponent} from "../../utilities/labels/labelled.directive";

@Component({
	selector: 'ev-header',
	templateUrl: './header.component.html',
	standalone: true,
	imports: [CommonModule, NgbDropdownModule, LanguageSelectorComponent, LabelPipe],
	providers: [LabelService]
})
export class HeaderComponent extends LabelledHostlessComponent {
	/**
	 * The `color` property should be a string representing a color in hexadecimal format.
	 *
	 * @type {string}
	 * @example
	 * color: string = '#FFFFFF'; // White color
	 */
	@Input() color?: string;

	/**
	 * The `version` input property is required and should be provided in a specific format.
	 * This property is used to set the version number of the application in the header component.
	 *
	 * @Input
	 * @required
	 * @type {string}
	 *
	 * @example
	 * version: string = 'e-voting-1.0.0.0';
	 */
	@Input({required: true})
	version: string = '';


	/**
	 * The `title` input property is required and should be provided in a specific format.
	 * This property is used to set the translation key of the title of the application in the header component.
	 *
	 * @Input
	 * @required
	 * @type {string}
	 *
	 * @example
	 * title: string = 'project.title.key';
	 */
	@Input({required: true})
	title: string = '';

	colorMode: string = 'dark';

	ngOnChanges(changes: SimpleChanges): void {
		if (this.color) {
			this.setTextColorWithBackgroundContrast();
		}
	}

	setTextColorWithBackgroundContrast(){
		if (!this.color) {
			this.colorMode = 'dark';
		} else{
			var r = parseInt(this.color.substring(1,3),16);
			var g = parseInt(this.color.substring(3,5),16);
			var b = parseInt(this.color.substring(5,7),16);
			var yiq = ((r*299)+(g*587)+(b*114))/1000;
			this.colorMode =  (yiq >= 128) ? 'light' : 'dark';
		}
	}

}
