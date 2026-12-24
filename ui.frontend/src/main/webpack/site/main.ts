import 'bootstrap';
import './main.scss';
import { initShopSphere } from '../components/index';

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initShopSphere);
} else {
    initShopSphere();
}
