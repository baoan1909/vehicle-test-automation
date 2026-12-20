package qa

import com.kms.katalon.core.configuration.RunConfiguration
import java.awt.Color
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import javax.imageio.ImageIO

class AcceptanceOcrReview {
    static File sourcePhoto() {
        String configured = System.getenv('QA_OCR_IMAGE') ?:
            'C:/DiskD/GitHub/License-Plate-Recognition-YOLOv7-and-CNN-Model/data/vietnamese-license-plate-detection/images/test/xemay775.jpg'
        File image = new File(configured)
        if (!image.isFile() || !image.canRead()) {
            throw new PreconditionMissing('Không đọc được ảnh biển số QA: '+image.name)
        }
        return image
    }

    static File cameraFromPhoto(File photo) {
        BufferedImage input = ImageIO.read(photo)
        if (input == null) throw new PreconditionMissing('Không giải mã được ảnh OCR: '+photo.name)

        int width = 640
        int height = 480
        double scale = Math.min(width / (double)input.width,height / (double)input.height)
        int photoWidth = Math.round(input.width * scale) as int
        int photoHeight = Math.round(input.height * scale) as int
        BufferedImage frame = new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB)
        Graphics2D canvas = frame.createGraphics()
        try {
            canvas.setColor(Color.BLACK)
            canvas.fillRect(0,0,width,height)
            canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            canvas.drawImage(input,(width-photoWidth).intdiv(2),(height-photoHeight).intdiv(2),photoWidth,photoHeight,null)
        } finally {
            canvas.dispose()
        }

        // Chrome's file-backed test camera receives one repeating YUV420 frame.
        int pixelCount = width*height
        byte[] luma = new byte[pixelCount]
        byte[] cb = new byte[pixelCount.intdiv(4)]
        byte[] cr = new byte[pixelCount.intdiv(4)]
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = frame.getRGB(x,y)
                int r = (rgb >> 16) & 255
                int g = (rgb >> 8) & 255
                int b = rgb & 255
                luma[y*width+x] = (byte)(16 + ((66*r+129*g+25*b+128) >> 8))
                if ((x & 1) == 0 && (y & 1) == 0) {
                    int uvIndex = y.intdiv(2)*width.intdiv(2)+x.intdiv(2)
                    cb[uvIndex] = (byte)(128 + ((-38*r-74*g+112*b+128) >> 8))
                    cr[uvIndex] = (byte)(128 + ((112*r-94*g-18*b+128) >> 8))
                }
            }
        }
        File file = Files.createTempFile('coparking-qa-ocr-','.y4m').toFile()
        try {
            file.withOutputStream { out ->
                out.write("YUV4MPEG2 W640 H480 F30:1 Ip A1:1 C420jpeg\nFRAME\n".getBytes(StandardCharsets.US_ASCII))
                out.write(luma)
                out.write(cb)
                out.write(cr)
            }
            return file
        } catch (Exception problem) {
            Files.deleteIfExists(file.toPath())
            throw problem
        }
    }

    static void configureCamera(File media) {
        List<String> args = ['--window-size=1440,1000','--disable-notifications',
            '--use-fake-device-for-media-stream','--use-fake-ui-for-media-stream',
            '--use-file-for-fake-video-capture='+media.absolutePath]
        if (Support.config().headless != false) args.add('--headless=new')
        RunConfiguration.setWebDriverPreferencesProperty('args',args)
    }

    static String lotLabel(Map lot) { lot.code+' — '+lot.name }

    static String laneLabel(Map lane) { lane.code ?: lane.name }

    static String buttonContaining(String label) { '//button[not(@aria-label) and contains(normalize-space(.),'+Support.JSON.toJson(label)+')]' }

    static boolean awaitOcrReview() {
        String review = '//*[self::p or self::span][starts-with(normalize-space(.),"Cần kiểm tra lại biển số") or starts-with(normalize-space(.),"Chưa nhận diện được biển số") or starts-with(normalize-space(.),"Đã nhận diện biển số")]'
        def ready = AcceptanceDesktop.xpath('Kết quả OCR trả về trên màn hình',review)
        return com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords.waitForElementVisible(
            ready,Support.timeout(),com.kms.katalon.core.model.FailureHandling.OPTIONAL)
    }
}
