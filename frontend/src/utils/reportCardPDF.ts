import html2canvas from 'html2canvas'
import jsPDF from 'jspdf'

/**
 * Generate PDF from report card element
 * @param elementId - The ID of the HTML element to capture
 * @param filename - The filename for the generated PDF
 */
export const generateReportCardPDF = async (elementId: string, filename: string = 'report-card.pdf') => {
  try {
    const element = document.getElementById(elementId)
    
    if (!element) {
      throw new Error(`Element with ID "${elementId}" not found`)
    }

    // Capture the element as canvas
    const canvas = await html2canvas(element, {
      scale: 2, // Higher scale for better quality
      useCORS: true, // Enable CORS for images
      logging: false,
      backgroundColor: '#ffffff',
    })

    // Calculate dimensions
    const imgData = canvas.toDataURL('image/png')
    const imgWidth = 210 // A4 width in mm
    const imgHeight = (canvas.height * imgWidth) / canvas.width

    // Create PDF
    const pdf = new jsPDF('p', 'mm', 'a4')
    
    // Add image to PDF
    pdf.addImage(imgData, 'PNG', 0, 0, imgWidth, imgHeight)
    
    // Save PDF
    pdf.save(filename)
    
    return true
  } catch (error) {
    console.error('Failed to generate PDF:', error)
    throw error
  }
}

/**
 * Print report card directly
 * @param elementId - The ID of the HTML element to print
 */
export const printReportCard = (elementId: string) => {
  const element = document.getElementById(elementId)
  
  if (!element) {
    console.error(`Element with ID "${elementId}" not found`)
    return
  }

  // Create a new window for printing
  const printWindow = window.open('', '_blank')
  
  if (printWindow) {
    const printContent = element.innerHTML
    const printStyles = `
      <style>
        body { margin: 0; padding: 20px; }
        @media print {
          body { margin: 0; padding: 0; }
          .no-print { display: none; }
        }
      </style>
    `
    
    printWindow.document.write(`
      <!DOCTYPE html>
      <html>
        <head>
          <title>Report Card</title>
          ${printStyles}
        </head>
        <body>
          ${printContent}
        </body>
      </html>
    `)
    
    printWindow.document.close()
    printWindow.onload = () => {
      printWindow.print()
    }
  }
}
